"""The clean-up never offers what a TV needs: tools/clean-catalog.tsv and the rules that build it (gen-clean-catalog.py)."""
import importlib.util
from pathlib import Path
import unittest

TOOLS = Path(__file__).resolve().parent
spec = importlib.util.spec_from_file_location("gen", TOOLS / "gen-clean-catalog.py")
gen = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen)


def rows():
    for line in (TOOLS / "clean-catalog.tsv").read_text(encoding="utf-8").splitlines():
        if line and not line.startswith("#"):
            package, tvs, kept, kind, note = (line.split("\t") + [""] * 5)[:5]
            yield package, kind, note


class CleanCatalogTests(unittest.TestCase):
    def test_what_a_tv_needs_is_never_offered(self):
        for package, note in [
            ("com.tcl.versionUpdateApp", "firmware updater"),
            ("com.mediatek.tv.systemupdater", "automatic OTA firmware updates"),
            ("com.android.dynsystem", "Dynamic System Updates"),
            ("com.xiaomi.mitv.updateservice", ""),
            ("com.softwinner.settingsassist", "settings OTA activity; re-enable with the OTA packages"),
            ("com.google.android.apps.mediashell", "Chromecast built-in"),
            ("com.tcl.miracast", ""),
            ("com.homwee.mmp.screenshare", "re-enable to mirror a screen"),
            ("com.mediatek.AirplayAPK", "AirPlay"),
            ("com.sony.huey.dlna.module", ""),
            ("com.google.android.katniss", "Google Assistant / voice search"),
            ("com.tcl.smartalexa", "Alexa"),
            ("com.google.android.marvin.talkback", "TalkBack"),
            ("mediatek.factorymenu.ui", ""),
        ]:
            self.assertTrue(gen.needed(package, note), package)

    def test_ads_and_trackers_caught_by_a_word_are_still_offered(self):
        for package, note in [
            ("com.amazon.tv.easyupgrade", "upgrade promotions"),
            ("org.droidtv.nettvadvert", "ad widget, ad data cache and an ad-impression accessibility service"),
            ("com.sony.dtv.multiscreendemo", "in-store demo"),
            ("com.google.android.tvrecommendations", "recommendation rows"),
            ("com.tcl.bootadservice", "full-screen ad before Home"),
        ]:
            self.assertFalse(gen.needed(package, note), package)

    def test_the_published_list_follows_the_rules(self):
        for package, kind, note in rows():
            self.assertFalse(gen.NEVER.search(package), package)
            self.assertFalse(gen.needed(package, note), package)


if __name__ == "__main__":
    unittest.main()
