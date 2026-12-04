# drawable name -> list of launcher components (package/activity). Unknown activities are harmless.
M = {
 "phone": ["com.google.android.dialer/com.google.android.dialer.extensions.GoogleDialtactsActivity",
           "com.google.android.dialer/com.android.dialer.main.impl.MainActivity",
           "com.android.dialer/com.android.dialer.main.impl.MainActivity",
           "com.android.dialer/com.android.dialer.DialtactsActivity"],
 "messages": ["com.google.android.apps.messaging/com.google.android.apps.messaging.ui.ConversationListActivity",
              "com.android.mms/com.android.mms.ui.ConversationList"],
 "tut": ["com.midotheeng.ankh/com.midotheeng.ankh.MainActivity",
"com.google.android.contacts/com.android.contacts.activities.PeopleActivity",
              "com.android.contacts/com.android.contacts.activities.PeopleActivity"],
 "eye": ["com.nothing.camera/com.android.camera.CameraLauncher",
         "com.nothing.camera/com.nothing.camera.CameraActivity",
         "com.nothing.camera/com.android.camera.CameraActivity",
         "com.google.android.GoogleCamera/com.android.camera.CameraLauncher",
         "com.android.camera/com.android.camera.Camera",
         "com.mediatek.camera/com.mediatek.camera.CameraLauncher",
         "app.tint.filters/app.tint.CameraActivity"],
 "gallery": ["com.nothing.gallery/com.nothing.gallery.MainActivity",
             "com.nothing.gallery/com.android.gallery3d.app.GalleryActivity",
             "com.google.android.apps.photosgo/com.google.android.apps.photosgo.home.HomeActivity"],
 "nefertiti": ["com.google.android.apps.photos/com.google.android.apps.photos.home.HomeActivity"],
 "sphinx": ["com.google.android.apps.authenticator2/com.google.android.apps.authenticator.AuthenticatorActivity",
            "com.azure.authenticator/com.azure.authenticator.ui.PhoneFactorActivity",
            "com.x8bit.bitwarden/com.x8bit.bitwarden.MainActivity",
            "com.google.android.gms/com.google.android.gms.app.settings.GoogleSettingsLink"],
 "settings": ["com.android.settings/com.android.settings.Settings"],
 "clock": ["com.google.android.deskclock/com.android.deskclock.DeskClock",
           "com.android.deskclock/com.android.deskclock.DeskClock"],
 "calculator": ["com.google.android.calculator/com.android.calculator2.Calculator",
                "com.android.calculator2/com.android.calculator2.Calculator"],
 "calendar": ["com.google.android.calendar/com.android.calendar.AllInOneCalendarActivity",
              "com.google.android.calendar/com.google.android.calendar.AllInOneCalendarActivity"],
 "files": ["com.google.android.apps.nbu.files/com.google.android.apps.nbu.files.home.HomeActivity",
           "com.google.android.documentsui/com.android.documentsui.LauncherActivity",
           "com.android.documentsui/com.android.documentsui.LauncherActivity"],
 "mail": ["com.google.android.gm/com.google.android.gm.ConversationListActivityGmail",
          "com.microsoft.office.outlook/com.microsoft.office.outlook.MainActivity",
          "com.microsoft.office.outlook/com.acompli.acompli.CentralActivity"],
 "browser": ["com.android.chrome/com.google.android.apps.chrome.Main",
             "org.mozilla.firefox/org.mozilla.fenix.HomeActivity",
             "com.brave.browser/com.google.android.apps.chrome.Main",
             "com.microsoft.emmx/com.microsoft.ruby.Main",
             "com.sec.android.app.sbrowser/com.sec.android.app.sbrowser.SBrowserMainActivity"],
 "search": ["com.google.android.googlequicksearchbox/com.google.android.googlequicksearchbox.SearchActivity"],
 "lens": ["com.google.ar.lens/com.google.vr.apps.ornament.app.lens.LensLauncherActivity"],
 "star": ["com.google.android.apps.bard/com.google.android.apps.bard.shellapp.BardEntryPointActivity",
          "com.openai.chatgpt/com.openai.chatgpt.MainActivity",
          "ai.perplexity.app.android/ai.perplexity.app.android.ui.main.MainActivity",
          "com.deepseek.chat/com.deepseek.chat.MainActivity"],
 "ibis": ["com.anthropic.claude/com.anthropic.claude.mainactivity.MainActivity",
          "com.anthropic.claude/com.anthropic.claude.MainActivity"],
 "maps": ["com.google.android.apps.maps/com.google.android.maps.MapsActivity",
          "com.waze/com.waze.FreeMapAppActivity"],
 "video": ["com.google.android.youtube/com.google.android.youtube.app.honeycomb.Shell$HomeActivity",
           "com.google.android.youtube/com.google.android.apps.youtube.app.watchwhile.WatchWhileActivity",
           "app.revanced.android.youtube/com.google.android.youtube.app.honeycomb.Shell$HomeActivity"],
 "music_yt": ["com.google.android.apps.youtube.music/com.google.android.apps.youtube.music.activities.MusicActivity"],
 "store": ["com.android.vending/com.android.vending.AssetBrowserActivity"],
 "whatsapp": ["com.whatsapp/com.whatsapp.home.ui.HomeActivity", "com.whatsapp/com.whatsapp.Main",
              "com.whatsapp.w4b/com.whatsapp.home.ui.HomeActivity", "com.whatsapp.w4b/com.whatsapp.Main"],
 "telegram": ["org.telegram.messenger/org.telegram.ui.LaunchActivity",
              "org.telegram.messenger.web/org.telegram.ui.LaunchActivity"],
 "instagram": ["com.instagram.android/com.instagram.mainactivity.LauncherActivity",
               "com.instagram.android/com.instagram.mainactivity.InstagramMainActivity"],
 "facebook": ["com.facebook.katana/com.facebook.katana.LoginActivity",
              "com.facebook.katana/com.facebook.katana.activity.FbMainTabActivity"],
 "chat": ["com.facebook.orca/com.facebook.orca.auth.StartScreenActivity",
          "com.microsoft.teams/com.microsoft.skype.teams.Launcher",
          "com.discord/com.discord.main.MainDefault", "com.discord/com.discord.app.AppActivity$Main",
          "com.google.android.apps.dynamite/com.google.android.apps.dynamite.startup.StartUpActivity"],
 "x": ["com.twitter.android/com.twitter.android.StartActivity"],
 "snapchat": ["com.snapchat.android/com.snap.mushroom.MainActivity"],
 "netflix": ["com.netflix.mediaclient/com.netflix.mediaclient.ui.launch.UIWebViewActivity"],
 "spotify": ["com.spotify.music/com.spotify.music.MainActivity", "com.anghami/com.anghami.ui.activity.SplashActivity"],
 "strava": ["com.strava/com.strava.SplashActivity", "com.strava/com.strava.view.splash.SplashActivity"],
 "linkedin": ["com.linkedin.android/com.linkedin.android.authenticator.LaunchActivity"],
 "meet": ["com.google.android.apps.tachyon/com.google.android.apps.tachyon.MainActivity",
          "us.zoom.videomeetings/com.zipow.videobox.LauncherActivity",
          "com.google.android.apps.meetings/com.google.android.apps.meetings.MainActivity"],
 "drive": ["com.google.android.apps.docs/com.google.android.apps.docs.app.NewMainProxyActivity",
           "com.microsoft.skydrive/com.microsoft.skydrive.MainActivity",
           "com.dropbox.android/com.dropbox.android.activity.DropboxBrowser"],
 "scroll": ["com.adobe.reader/com.adobe.reader.AdobeReader",
            "com.google.android.apps.docs.editors.docs/com.google.android.apps.docs.editors.homescreen.HomescreenActivity",
            "com.microsoft.office.officehubrow/com.microsoft.office.officesuite.OfficeSuiteActivity",
            "com.microsoft.office.word/com.microsoft.office.apphost.LaunchActivity"],
 "notes": ["com.google.android.keep/com.google.android.keep.activities.BrowseActivity",
           "com.nothing.notes/com.nothing.notes.MainActivity",
           "com.microsoft.office.onenote/com.microsoft.office.onenote.ui.ONMSplashActivity"],
 "weather": ["com.nothing.weather/com.nothing.weather.MainActivity",
             "com.google.android.apps.weather/com.google.android.apps.weather.home.HomeActivity"],
 "recorder": ["com.nothing.soundrecorder/com.nothing.soundrecorder.MainActivity",
              "com.nothing.recorder/com.nothing.recorder.MainActivity",
              "com.google.android.apps.recorder/com.google.android.apps.recorder.ui.MainActivity"],
 "nothing": ["com.nothing.ntessentialspace/com.nothing.ntessentialspace.MainActivity",
             "com.nothing.launcher/com.nothing.launcher.settings.LauncherSettingsActivity"],
 "earbuds": ["com.nothing.smartcenter/com.nothing.smartcenter.MainActivity",
             "com.nothing.ear.app/com.nothing.ear.MainActivity"],
 "watch": ["com.nothing.cmf.watch/com.nothing.cmf.watch.MainActivity",
           "com.nothing.cmf.watch/com.nothing.cmf.watch.ui.SplashActivity"],
 "wallet": ["com.google.android.apps.walletnfcrel/com.google.commerce.tapandpay.android.wallet.WalletActivity"],
 "translate": ["com.google.android.apps.translate/com.google.android.apps.translate.TranslateActivity"],
 "chariot": ["com.careem.acma/com.careem.acma.splash.SplashActivity", "com.careem.acma/com.careem.superapp.feature.launcher.LauncherActivity",
             "com.ubercab/com.ubercab.presidio.app.core.root.RootActivity", "com.ubercab/com.ubercab.UberActivity"],
 "food": ["com.talabat/com.talabat.splash.presentation.ui.SplashActivity", "com.talabat/com.talabat.SplashActivity",
          "com.deliveroo.orderapp/com.deliveroo.orderapp.splash.ui.SplashActivity",
          "com.noon.buyerapp/com.noon.buyerapp.MainActivity"],
 "bag": ["com.amazon.mShop.android.shopping/com.amazon.mShop.home.HomeActivity",
         "com.amazon.mShop.android.shopping/com.amazon.mShop.splashscreen.StartupActivity",
         "com.alibaba.aliexpresshd/com.alibaba.aliexpresshd.home.ui.MainActivity"],
 "fitness": ["com.google.android.apps.fitness/com.google.android.apps.fitness.welcome.WelcomeActivity",
             "com.google.android.apps.healthdata/com.google.android.apps.healthdata.home.HomeActivity"],
 # --- Eng Ahmed's own apps ---
 "dock": ["com.midotheeng.dock/com.midotheeng.dock.MainActivity"],
 "relay": ["com.midotheeng.relay/com.midotheeng.relay.MainActivity"],
 "brief": ["com.midotheeng.brief/com.midotheeng.brief.MainActivity"],
 "shortcut": ["com.midotheeng.cue/com.midotheeng.cue.MainActivity"],
 "panel": [f"com.midotheeng.panel/com.midotheeng.panel.Icon_{c}" for c in ("ink", "ember", "green", "blue", "purple", "pink", "teal", "gold")]
          + ["com.midotheeng.panel/com.midotheeng.panel.MainActivity"],
 "tempo": ["com.midotheeng.tempo/com.midotheeng.tempo.MainActivity"],
 "platen": ["com.platen.app/com.platen.app.MainActivity"],
 "snag": ["com.midotheeng.snag/com.midotheeng.snag.MainActivity"],
 "pace": ["com.midotheeng.pace/com.midotheeng.pace.MainActivity"],
 "sheet": ["com.sheet.viewer/com.sheet.viewer.MainActivity"],
 "calcs": ["com.calcs.app/com.calcs.app.MainActivity"],
 "stripe": ["com.midotheeng.stripe/com.midotheeng.stripe.MainActivity"],
 "fullpressure": ["com.midotheeng.fullpressure/com.midotheeng.fullpressure.MainActivity"],
 "whitepage": ["app.whitepage.print/app.whitepage.MainActivity"],
 "rays": ["com.midotheeng.rays/com.midotheeng.rays.MainActivity"],
 "tint": [],  # Tint launches its camera; it shares the Eye of Horus via "eye"
 "shelf": ["com.shelf.reader/com.shelf.reader.MainActivity"],
 "printdrop": ["com.printdrop.app/com.printdrop.app.MainActivity"],
 "ankh": [],
}

CATEGORIES = [
 ("Pharaohs & gods", ["tut", "nefertiti", "sphinx", "king", "ra", "anubis_god", "maat", "heh", "ankh", "eye"]),
 ("System", ["phone", "messages", "gallery", "settings", "clock", "calculator", "calendar", "files", "weather", "notes", "recorder", "nothing", "earbuds", "watch"]),
 ("Google", ["search", "browser", "mail", "maps", "video", "music_yt", "store", "drive", "lens", "translate", "wallet", "meet", "fitness"]),
 ("Social & media", ["whatsapp", "telegram", "instagram", "facebook", "x", "snapchat", "chat", "linkedin", "netflix", "spotify", "music", "strava", "star", "ibis"]),
 ("Everyday", ["chariot", "food", "bag", "bank", "scroll", "torch", "mic", "tint"]),
 ("My apps", ["dock", "relay", "brief", "shortcut", "panel", "tempo", "platen", "snag", "pace", "sheet", "calcs", "stripe", "fullpressure", "whitepage", "rays", "shelf", "printdrop"]),
]

# --- added from the phone's 'missing apps' list (4 Dec 2026) ---
for _k, _v in {'phone': [], 'calendar': ['com.google.android.calendar/com.android.calendar.AllInOneActivity'], 'eye': ['com.nothing.camera/com.nothing.camera.activity.CameraActivity'], 'gallery': ['com.nothing.gallery/com.nothing.gallery.activity.EntryActivity'], 'weather': ['com.nothing.weather/com.nothing.weather.ui.main.MainActivity'], 'instagram': ['com.instagram.android/com.instagram.android.activity.MainTabActivity', 'com.instaprime.android/com.instagram.android.activity.MainTabActivity'], 'linkedin': ['com.linkedin.android/com.linkedin.android.authenticator.LaunchActivityDefault'], 'x': ['com.twitter.android/com.x.android.main.MainActivity'], 'telegram': ['org.telegram.messenger.web/org.telegram.messenger.DefaultIcon', 'org.telegram.messenger/org.telegram.messenger.DefaultIcon'], 'food': ['com.talabat/com.talabat.MainActivityUae', 'com.a5dr.app/com.a5dr.app.MainActivity'], 'bag': ['com.alibaba.aliexpresshd/com.aliexpress.app.FirstActivity', 'com.namshi.android/com.namshi.android.MainActivity', 'com.einnovation.temu/com.baogong.splash.activity.MainFrameActivity', 'com.zzkko/com.shein.welcome.WelcomeActivity'], 'sphinx': ['com.google.android.apps.authenticator2/com.google.android.apps.authenticator2.main.MainActivity', 'oracle.idm.mobile.authenticator/oracle.idm.mobile.authenticator.ui.SplashActivity', 'com.google.android.apps.safetyhub/com.google.android.apps.safetyhub.LauncherActivity', 'free.vpn.unblock.proxy.vpn.master.pro/free.vpn.unblock.proxy.vpn.master.pro.activity.GodActivity'], 'panel': ['com.midotheeng.panel2/com.midotheeng.panel.Icon_ink', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_ember', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_green', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_blue', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_purple', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_pink', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_teal', 'com.midotheeng.panel2/com.midotheeng.panel.Icon_gold', 'com.midotheeng.panel2/com.midotheeng.panel.MainActivity'], 'tint': ['app.tint.filters/app.tint.MainActivity'], 'fitness': ['com.fitbit.FitbitMobile/com.fitbit.HealthBrandedAlias', 'ae.damanhealth.daman/ae.damanhealth.daman.MainActivity', 'com.doh.sahatna/com.doh.sahatna.SplashActivity'], 'music': ['code.name.monkey.retromusic/code.name.monkey.retromusic.activities.MainActivity', 'com.piyush.music/com.piyush.music.activities.main.MainActivity', 'com.soundcloud.android/com.soundcloud.android.launcher.LauncherActivity'], 'scroll': ['com.google.android.apps.books/com.google.android.apps.books.app.BooksActivity', 'com.goodreads/com.goodreads.kindle.ui.activity.RoutingActivity', 'com.bilingify.readest/com.bilingify.readest.MainActivity', 'com.alamiyaalhoura.diwan/com.alamiyaalhoura.diwan.NativeSplashActivity', 'com.github.android/com.github.android.main.MainActivity', 'com.microsoft.office.powerpoint/com.microsoft.office.apphost.LaunchActivity'], 'calculator': ['com.google.android.apps.docs.editors.sheets/com.google.android.apps.docs.app.NewMainProxyActivity', 'com.microsoft.office.excel/com.microsoft.office.apphost.LaunchActivity', 'advanced.scientific.calculator.calc991.plus/advanced.scientific.calculator.calc991.plus.main.GlobalClustererRowShapeEmphasizerActivity'], 'notes': ['com.google.android.apps.tasks/com.google.android.apps.tasks.ui.TaskListsActivity'], 'files': ['com.alphainventor.filemanager/com.alphainventor.filemanager.activity.MainActivity'], 'drive': ['com.dubox.drive/com.dubox.drive.ui.Logo0LauncherActivity', 'com.google.android.apps.subscriptions.red/com.google.android.apps.subscriptions.red.LauncherActivity', 'org.chromium.webapk.a230d3693f964f17d_v2/org.chromium.webapk.shell_apk.h2o.H2OOpaqueMainActivity'], 'nothing': ['com.nothing.essentialapps/com.nothing.essentialapps.MainActivity', 'com.nothing.glyph/com.nothing.glyph.MainActivity', 'com.nothing.glyph.composer/com.nothing.glyph.composer.ui.MainActivity', 'com.nothing.rotom/com.nothing.rotom.MainActivity', 'org.chromium.webapk.a623a2ec7e8630efc_v2/org.chromium.webapk.shell_apk.h2o.H2OOpaqueMainActivity'], 'chariot': ['ae.gov.adnoc/ae.gov.adnoc.ui.onboarding.splash.view.SplashActivity', 'com.salik.smartsalik/com.salik.ui.main.MainActivity', 'parkin.ae.dev/parkin.ae.feature_launcher.LauncherActivity'], 'wallet': ['app.alansari/app.alansari.SplashActivity', 'co.tamara.user/co.tamara.user.DEFAULT', 'com.etisalat.ewallet/com.etisalat.ewallet.ui.splash.SplashActivity', 'com.taptapsend/com.taptapsend.MainActivity', 'com.axismarkets.thndr/com.axismarkets.thndr.MainActivity'], 'chat': ['im.thebot.messenger/im.thebot.SplashAliasUae', 'com.is.core.app/com.app.comera.ui.splash.SplashActivity', 'com.nglreactnative/com.nglreactnative.MainActivity'], 'store': ['com.huawei.appmarket/com.huawei.appmarket.MainActivity', 'zed.rainxch.githubstore/zed.rainxch.githubstore.MainActivity'], 'settings': ['ru.maximoff.apktool/ru.maximoff.apktool.SplashLightIcon'], 'snag': ['com.maheshtechnicals.sealplus/com.junkfood.seal.MainActivity'], 'rays': ['com.microsoft.appmanager/com.microsoft.appmanager.StartUpCoreActivity'], 'maps': ['com.google.android.apps.adm/com.google.android.apps.adm.activities.MainActivity'], 'lotus': ['com.pinterest/com.pinterest.activity.PinterestActivity', 'net.zedge.android/net.zedge.android.MainDefault'], 'video': ['com.google.android.videos/com.google.android.videos.GoogleTvEntryPoint', 'com.apple.atve.androidtv.appletv/com.apple.android.tv.MainActivity', 'com.creepsmile.dotplayer/com.creepsmile.dotplayer.MainActivity', 'com.imdb.mobile/com.imdb.mobile.HomeActivity', 'co.queue.app/co.queue.app.feature.splash.SplashActivity', 'com.shadeed.lydexpro/com.rtx.smar4.UI.SplashRTX'], 'games': ['com.google.android.play.games/com.google.android.gms.games.ui.destination.main.MainActivity', 'com.activision.callofduty.shooter/com.tencent.tmgp.cod.CODMPrivatePermissionActivity', 'com.ea.gp.fifamobile/com.ea.gp.fifamobile.FifaMainActivity', 'com.supercell.clashroyale/com.supercell.titan.GameApp', 'com.run.tower.defense/com.unity3d.player.MyMainPlayerActivity', 'com.nebula.blockbloom/com.unity3d.player.UnityPlayerActivity', 'com.nintendo.znca/com.nintendo.coral.ui.boot.BootActivity', 'com.lotuschess.app/com.lotuschess.app.MainActivity', 'org.lichess.mobileV2/org.lichess.mobileV2.MainActivity', 'com.pl.premierleague/com.pulselive.premierleague25.main.MainActivity'], 'government': ['abudhabi.tamm.live/ae.government.tamm.UAEFlagIcon', 'com.uaemoi.smartservices/com.uaemoi.app.SplashActivity', 'com.echannels.moismartservices/com.echannels.moismartservices.MainActivityNationalDay'], 'identity': ['ae.uaepass.mainapp/ae.uaepass.mainapp.core.platform.main.MainActivity'], 'bank': ['com.adcb.nexgen/com.adcb.bank.MainActivity', 'com.adib.mobile/com.adib.mobile.launcher.UAEFlagLauncher', 'com.emiratesnbd.android/com.emiratesnbd.mobile.ui.login.activity.LoginActivityDefaultAlias', 'com.fab.personalbanking/com.fab.personalbanking.SplashActivity', 'com.vipera.ts.starter.MashreqAE/com.mashreqmobileapp.SplashActivity'], 'home': ['com.google.android.apps.chromecast.app/com.google.android.apps.chromecast.app.DiscoveryActivity', 'com.huawei.smarthome/com.huawei.smarthome.login.LauncherActivity'], 'hotel': ['com.agoda.mobile.consumer/com.agoda.mobile.consumer.screens.splash.AppLauncherActivity', 'com.booking/com.booking.startup.HomeActivity', 'com.dayuse_hotels.dayuseus/com.dayuse_hotels.dayuseus.MainActivity'], 'flights': ['com.wego.android/com.wego.android.homebase.features.homescreen.HomeScreenBaseActivity', 'net.skyscanner.android.main/net.skyscanner.shell.ui.activity.SplashActivity'], 'telecom': ['com.Etisalat.ETIDA/com.etisalat.etida.composerevamp.splash.presentation.SplashActivity', 'com.virginmobile.uae/com.virginmobile.uae.ui.intro.IntroActivity'], 'owl': ['com.duolingo/com.duolingo.app.LoginActivity'], 'gym': ['com.lyfta/com.lyfta.MainActivity'], 'iconpack': ['app.iconpack.yume/app.iconpack.yume.MainActivity', 'com.blackline.iconpack/com.blackline.iconpack.activities.MainActivity', 'com.donnnno.arcticons/com.donnnno.arcticons.activities.MainActivity', 'com.donnnno.arcticons.light/com.donnnno.arcticons.activities.MainActivity', 'com.flawedkoncepts.kendi/com.flawedkoncepts.kendi.activities.MainActivity', 'com.froxot.cuscon/com.froxot.cuscon.activities.MainActivity', 'com.jndapp.lux.free.iconpack/com.jndapp.lux.free.iconpack.MainActivity', 'com.jndapp.minimal.widgets/com.jndapp.minimal.widgets.MainActivity', 'com.jndapp.nothing.widgets.pack/com.jndapp.nothing.widgets.pack.MainActivity', 'com.maxpatchs.freehepta/com.maxpatchs.freehepta.activities.MainActivity', 'com.one4studio.iconpack.mallow/com.one4studio.iconpack.MainActivity', 'com.simplified.gradient/com.simplified.gradient.activities.MainActivity', 'com.simplified.reborn/com.simplified.reborn.activities.MainActivity', 'com.softfabric.iconpack/com.softfabric.iconpack.activity.MainActivity', 'com.whicons.iconpack/com.whicons.iconpack.MainActivity', 'ddt.destroyer.icon.pack/dev.ddt.dashboard.engine.MainActivity', 'ddt.free.icon.packs/dev.ddt.dashboard.engine.MainActivity', 'dev.narikdesign.glyph/dev.narikdesign.glyph.MainActivity', 'dev.narikdesign.nothingadaptive/dev.narikdesign.nothingadaptive.MainActivity', 'free.pastel.icons.ddt/dev.ddt.dashboard.engine.MainActivity', 'one4studio.pixelperfect.iconpack.alineyellow/com.one4studio.iconpack.MainActivity', 'osmanonurkoc.lavien.lines.monet/osmanonurkoc.lavien.lines.monet.activities.MainActivity', 'unicorn.icons.theme.ddt/dev.ddt.dashboard.engine.MainActivity', 'vintage.icon.pack.ddt/dev.ddt.dashboard.engine.MainActivity', 'website.leifs.delta/website.leifs.delta.activities.MainActivity']}.items():
    M.setdefault(_k, [])
    M[_k] += [c for c in _v if c not in M[_k]]
CATEGORIES.insert(4, ("Life in the UAE", ["games", "government", "identity", "home", "hotel", "flights", "telecom", "owl", "gym", "lotus", "iconpack"]))

# --- Official apps keep their own icons (no Egyptian redraw) ---
OFFICIAL_PKGS = {
    "ae.gov.adnoc",                      # ADNOC Distribution
    "abudhabi.tamm.live",                # TAMM
    "ae.uaepass.mainapp",                # UAE PASS
    "com.uaemoi.smartservices",          # MOI UAE
    "com.echannels.moismartservices",    # UAEICP
    "com.doh.sahatna",                   # Sahatna (DoH)
    "ae.damanhealth.daman",              # Daman
}
for _k in M:
    M[_k] = [c for c in M[_k] if c.split("/")[0] not in OFFICIAL_PKGS]

# The Ankh app shows its own Tutankhamun icon
for _k in M:
    M[_k] = [c for c in M[_k] if not c.startswith("com.midotheeng.ankh/")]

# Other civilisations' emblems, shown in the icon gallery
import civs as _civs
CATEGORIES.append(("Roman Empire", ["sign_roman_" + k for k in _civs.ROMAN]))
CATEGORIES.append(("Islamic Golden Age", ["sign_islamic_" + k for k in _civs.ISLAMIC]))
