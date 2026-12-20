package tv.afnon.home;

/** What makes this build its own app: everything that names it or points at it, in one place. */
final class Brand {
    private Brand() {}

    static final String NAME = "Sakinah TV", NAME_AR = "سكينة تي في";
    /** Where releases are published: the updates and the phone app look here. */
    static final String REPO = "engao2011-coder/islamic--clear-tv-launcher";
    /**
     * The page to share: what it is, and how to install it. Empty hides the row in Settings, until the page is published
     * (the site's address is in site/astro.config.mjs; check that it opens on a phone before filling this in).
     */
    static final String SITE = "";
    /** The Buy Me a Coffee page. Empty hides the cup on Home and its row in Settings. */
    static final String COFFEE = "";
    /** The project it grew from (MIT), credited in Settings. */
    static final String ORIGIN = "https://github.com/egyjs/afnon-android-tv-launcher";
}
