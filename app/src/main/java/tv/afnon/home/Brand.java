package tv.afnon.home;

/** What makes this build its own app: everything that names it or points at it, in one place. */
final class Brand {
    private Brand() {}

    static final String NAME = "Sakinah TV", NAME_AR = "سكينة تي في";
    /** Where releases are published: the updates and the phone app look here. */
    static final String REPO = "sakinah-tv/Sakinah-TV";
    /**
     * The page to share: what it is, and how to install it. Empty hides the row in Settings. This short address is its own
     * repo (sakinah-tv.github.io) that forwards to the page, site/, at /Sakinah-TV/.
     */
    static final String SITE = "https://sakinah-tv.github.io";
    /** The Ko-fi / Buy Me a Coffee page. Empty hides the cup on Home and its row in Settings. */
    static final String COFFEE = "https://ko-fi.com/gedoosman";
    /** The project it grew from (MIT). */
    static final String ORIGIN = "https://github.com/egyjs/afnon-android-tv-launcher";
}
