# Changelog

## [4.0.0](https://github.com/rasagyavatsal/HomeoRemedica-android/compare/v3.17.0...v4.0.0) (2026-12-27)


### ⚠ BREAKING CHANGES

* replace Android app with HomoeoLM web shutdown notice

### Features

* replace Android app with HomoeoLM web shutdown notice ([5c78387](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/5c78387e7fbb92322aa071b240009910436a0d8a))

## [3.17.0](https://github.com/rasagyavatsal/HomeoRemedica-android/compare/v3.16.0...v3.17.0) (2026-12-24)


### Features

* reframe Android copy and Play listing as educational book reference and personalize greetings ([93eae01](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/93eae01ec1b8ed59a722182b92390f5ed76370af))


### Bug Fixes

* **auth:** make sign-in and email verification gates mandatory ([c18cb80](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/c18cb80a676f8721e4265875d11fb848bceff16a))
* **auth:** tighten landscape mandatory auth padding on short screens ([5170785](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/5170785f9d2f736ca406c86a2576653392c9ac6f))
* **auth:** wait for launch screen before composing auth gates and close rail in undo test ([a84f54c](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/a84f54c31246405266968d143f6491d124cc3c2f))

## [3.16.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.15.0...v3.16.0) (2026-12-22)


### Features

* warm up on signed-in composer focus instead of app resume ([29657ff](https://github.com/rasagyavatsal/homeoremedica-android/commit/29657ff5bf10135193e53aa70e1e23e75ad324d9))

## [3.15.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.14.0...v3.15.0) (2026-12-22)


### Features

* **auth:** open sign-in first and add inline sign-in button on auth errors ([d57a2ea](https://github.com/rasagyavatsal/homeoremedica-android/commit/d57a2ea1cb34e50037c66d0a43163baec59a2b9e))
* **billing:** show plan usage and plain website upgrade notice ([ab24a2a](https://github.com/rasagyavatsal/homeoremedica-android/commit/ab24a2ab5cd787420a852be809d37d729783ce21))


### Bug Fixes

* **auth:** latch auto-opened sign-in dialog so signup sends verification email ([686bf93](https://github.com/rasagyavatsal/homeoremedica-android/commit/686bf93d29f1f0b23ea2cb72e7db867705a417f8))
* **billing:** refresh usage after mid-stream stop and show cancellation end date ([908c7e9](https://github.com/rasagyavatsal/homeoremedica-android/commit/908c7e9fbd9d2fbb4c022eabb2358322d8330da3))
* **report:** use vatsalrasagya1@gmail.com for answer reports ([4cb4b7b](https://github.com/rasagyavatsal/homeoremedica-android/commit/4cb4b7bee07a5c829b71e32956cb521363b14239))

## [3.14.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.13.0...v3.14.0) (2026-12-21)


### Features

* add fast and deep HomoeoLM-1 modes and stream progress ([41905f4](https://github.com/rasagyavatsal/homeoremedica-android/commit/41905f461854a5e47701abe9dbb9a9ffc0d1bf97))
* add HomoeoLM-1 model picker under chat title ([aed74d1](https://github.com/rasagyavatsal/homeoremedica-android/commit/aed74d179d33f064ea4d3b69928ec205182f4e2e))
* add mode toggle, remove citations UI, and update legal copy ([4536f0d](https://github.com/rasagyavatsal/homeoremedica-android/commit/4536f0d7314d73c6a10caaf1da42c5e246e5da56))
* move mode toggle into composer, render GFM tables, and add debug SHA ([87c4ac1](https://github.com/rasagyavatsal/homeoremedica-android/commit/87c4ac1386cdb9ea20b70747df89f305cf1fee23))
* use Material 3 Expressive connected button group for mode toggle ([a0d9898](https://github.com/rasagyavatsal/homeoremedica-android/commit/a0d9898ae778ab33b8c6b8ea4c29477f0fc0767b))
* warm up Memory Model when app opens or resumes ([f9df348](https://github.com/rasagyavatsal/homeoremedica-android/commit/f9df348cdfff565cc80aa9a2fa4d9047f8cca2f0))


### Bug Fixes

* avoid double-measuring table cells in MarkdownText ([a18b5c3](https://github.com/rasagyavatsal/homeoremedica-android/commit/a18b5c3a8510f6aa97a0b234ce70df831587869b))
* keep sidebar wordmark on one line without hiding theme toggle ([c188399](https://github.com/rasagyavatsal/homeoremedica-android/commit/c18839918d588e64a84549a8f025f8f91e80018e))
* polish table layout, composer counter, and welcome emblem ([488b6df](https://github.com/rasagyavatsal/homeoremedica-android/commit/488b6df1451c0b14bd37ef4ae394f143a7e978dd))
* preserve stopped status, guest chats on unverified sign-up, and pending questions ([7f418e1](https://github.com/rasagyavatsal/homeoremedica-android/commit/7f418e10953da4effcaffffe9665ad76dcab3753))
* preserve updatedAt on undo, show stopped placeholder, and update legal copy ([70aeb31](https://github.com/rasagyavatsal/homeoremedica-android/commit/70aeb3167c32b0a38ed341b1173e4f1f6584abf5))
* remove ButtonGroup width animation glitch from mode toggle ([504500a](https://github.com/rasagyavatsal/homeoremedica-android/commit/504500acc9a9fd699adf9090f9e27ccbccbd04d2))
* stack HomeoRemedica wordmark tightly on launch screen ([5af9a4c](https://github.com/rasagyavatsal/homeoremedica-android/commit/5af9a4cdf892e764bac377fdd23413c23b4b8329))

## [3.13.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.12.0...v3.13.0) (2026-12-17)


### Features

* save guest chats and ratings via anonymous Firebase auth and convert on sign-in ([5fd3c8d](https://github.com/rasagyavatsal/homeoremedica-android/commit/5fd3c8dab26ac613583b2f76cb6976b198a6dd58))

## [3.12.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.11.0...v3.12.0) (2026-12-17)


### Features

* pair Newsreader headings and answers with DM Sans controls ([47728bb](https://github.com/rasagyavatsal/homeoremedica-android/commit/47728bb816b1c62696c59767c1c794e1d0767bb4))
* **ui:** use Source Sans 3 fonts matching web ([e952bba](https://github.com/rasagyavatsal/homeoremedica-android/commit/e952bba5ec3ebbb66a0b815afbbf8d12a8c849de))
* use Manrope for branding, headings and replies ([d112753](https://github.com/rasagyavatsal/homeoremedica-android/commit/d1127535f097709a08da93ad9d230fbc19f0c65d))
* use upright Fraunces and Manrope throughout ([c632daa](https://github.com/rasagyavatsal/homeoremedica-android/commit/c632daa5ea01c37d328e902543ed0b117e230353))


### Bug Fixes

* keep Markdown code in the shared Manrope family ([e164fc0](https://github.com/rasagyavatsal/homeoremedica-android/commit/e164fc06bec194eea228a267304a029d69324764))
* preserve Manrope weight across the slanted Android wordmark ([7b95bc9](https://github.com/rasagyavatsal/homeoremedica-android/commit/7b95bc9149728971503385a192f70f9ad00135c4))

## [3.11.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.10.0...v3.11.0) (2026-12-16)


### Features

* animate the chat's remaining jumps on Material's springs ([e330c0f](https://github.com/rasagyavatsal/homeoremedica-android/commit/e330c0fd27364e2580e5898cfe0a597046b288d3))
* animate the top bar's title and new-chat button on Material's springs ([c9beb6d](https://github.com/rasagyavatsal/homeoremedica-android/commit/c9beb6d511b9fd146f24a90b12254e14b4a08dbf))
* fade between the chats and the line saying there are none ([8739b5b](https://github.com/rasagyavatsal/homeoremedica-android/commit/8739b5ba074f6dd0989383d04196cea63ff1ca6c))
* grow a feedback reason's check on Material's spatial spring ([2badebd](https://github.com/rasagyavatsal/homeoremedica-android/commit/2badebdfa95b44afc8621d024f67917268cefc65))
* move chats in the list on Material's springs ([043c32a](https://github.com/rasagyavatsal/homeoremedica-android/commit/043c32af096e6b9ae8919a8818da880b880ccf3b))
* move full-screen dialogs on Material's springs and predictive back ([d58a950](https://github.com/rasagyavatsal/homeoremedica-android/commit/d58a950e1d8b3bacd42950f5c6aa192675bacc7d))
* open phones' chats in a full-screen panel ([dad1b3c](https://github.com/rasagyavatsal/homeoremedica-android/commit/dad1b3cee61461ec0013c17ea1fbeee6e0ed0b56))
* pull phones' chats panel open with the finger ([5af6036](https://github.com/rasagyavatsal/homeoremedica-android/commit/5af6036f5ee71480aab87f91ebed2fe3acb98536))
* refine Material 3 Expressive surfaces, typography, and layout polish ([df9f1ab](https://github.com/rasagyavatsal/homeoremedica-android/commit/df9f1ab5112ff8f68ef00c7573cdf5c241194d22))


### Bug Fixes

* drop an answer's comment when its rating changes ([86de7fa](https://github.com/rasagyavatsal/homeoremedica-android/commit/86de7fa470b55e70588b53824ae0cd6b5af1cbf6))
* give the emphasized type styles their Material 3 Expressive weights ([ae31bf6](https://github.com/rasagyavatsal/homeoremedica-android/commit/ae31bf671b4abbff65e6b355231f06d8b08840ca))
* keep a citation chip on the line of the word before it ([d423cdd](https://github.com/rasagyavatsal/homeoremedica-android/commit/d423cdda84441637c81964fbe30ac9ec32ab5127))
* keep both digits of a two-digit citation chip ([ce7749a](https://github.com/rasagyavatsal/homeoremedica-android/commit/ce7749a801525beb61119083b9f47afae62d053a))
* line a signed-in answer's buttons up with its text on phones ([5d2563d](https://github.com/rasagyavatsal/homeoremedica-android/commit/5d2563d0877f5beab4d58baf125e789dfefba975))
* line the account sheet's theme picker up with the lists around it ([9e67ab8](https://github.com/rasagyavatsal/homeoremedica-android/commit/9e67ab888ee5febcf2d6b17fdd4d61a244a1f583))
* **ui:** align composer send button and remove reference swipe overscroll stretch ([53ed65d](https://github.com/rasagyavatsal/homeoremedica-android/commit/53ed65d29426c3f92a350c91e0396c9497a4fbfc))
* **ui:** refine chat pills, settings page, search bar, and swipe motion ([6681c5a](https://github.com/rasagyavatsal/homeoremedica-android/commit/6681c5aee31ef638d9039d6bffe6992dc618204c))


### Performance Improvements

* crossfade a change of theme over a picture of the old one ([a18778a](https://github.com/rasagyavatsal/homeoremedica-android/commit/a18778a9b2487f81b42da0dcf3dd4244f1a42eae))
* keep the chats panel composed while it is away ([5006569](https://github.com/rasagyavatsal/homeoremedica-android/commit/5006569af1a78dac10e2f317b31291cf64045027))

## [3.10.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.9.0...v3.10.0) (2026-12-10)


### Features

* add a Material 3 theme in the brand's green ([09ee27e](https://github.com/rasagyavatsal/homeoremedica-android/commit/09ee27e65aa579454a63ebd9eeb81856a3d851a7))
* give the chats rail Material's search bar, FAB and grouped menu ([e0d02f6](https://github.com/rasagyavatsal/homeoremedica-android/commit/e0d02f646a0a01a9ce739f17ab4e55c0738c3e49))
* give the sign-in pages an Expressive hero ([76dc234](https://github.com/rasagyavatsal/homeoremedica-android/commit/76dc234e294a05b8c01a8c33101d70075d60df08))
* lay out the chat with Material 3 navigation ([9dceda8](https://github.com/rasagyavatsal/homeoremedica-android/commit/9dceda862c1a31cb55d93dd63775ea2d7f87fb13))
* make the composer a Material text field and the top bars Expressive ([494faa6](https://github.com/rasagyavatsal/homeoremedica-android/commit/494faa6f289da0018834cb25ca92d5c005e9c2a3))
* open legal pages in a full-screen dialog with a large flexible bar ([4ac0abf](https://github.com/rasagyavatsal/homeoremedica-android/commit/4ac0abf52ee18b2f870c333b22b07f42c3cd261c))
* put answer actions and thumbs in button groups and citations in badges ([28f5ea3](https://github.com/rasagyavatsal/homeoremedica-android/commit/28f5ea326b2f4ae33c8954e59c189c67e8a75625))
* redesign the app in Material 3 Expressive ([31b0d77](https://github.com/rasagyavatsal/homeoremedica-android/commit/31b0d778d9c4174d964a7fd7db84f1a61d9706db))
* show answers, ratings and sources with Material 3 ([deeddf1](https://github.com/rasagyavatsal/homeoremedica-android/commit/deeddf108a45a0228791cb3d44d9a8e65a01e587))
* show chats and the account with Material 3 ([85fdd89](https://github.com/rasagyavatsal/homeoremedica-android/commit/85fdd89bc7de91b4625ecdca911770a728ee174c))
* show dialogs and sign-in with Material 3 ([810aaa7](https://github.com/rasagyavatsal/homeoremedica-android/commit/810aaa7a53c4a6d3e0e60f7366a724e8031f50a8))
* use Expressive menus and segmented lists for the account ([05809ba](https://github.com/rasagyavatsal/homeoremedica-android/commit/05809bab6097877f2b3ce3f4a5b0dfa9312c61cd))
* use Material Symbols for the app's icons ([5ef9ace](https://github.com/rasagyavatsal/homeoremedica-android/commit/5ef9ace76dd130bb77c224ee52c3e463fe599e45))


### Bug Fixes

* correct website URL in Play Store listing ([7acbf7c](https://github.com/rasagyavatsal/homeoremedica-android/commit/7acbf7c131b7d1b36e309184c5e3a5d134b7253f))
* give the drawer's New chat button an accessible name ([7ed468a](https://github.com/rasagyavatsal/homeoremedica-android/commit/7ed468ab06d5a737d7967939976652c7b570b01d))
* keep a source's book name whole in a narrow sources panel ([053c7a7](https://github.com/rasagyavatsal/homeoremedica-android/commit/053c7a7b3c66b32c39336f6b9227820c35115d10))
* keep the account sheet's bar icons readable when the theme changes ([9fcbe21](https://github.com/rasagyavatsal/homeoremedica-android/commit/9fcbe218cee9c325d2545cb3857ba6dc65c2265b))
* line the wide chat title up with the conversation beside a cutout ([4499177](https://github.com/rasagyavatsal/homeoremedica-android/commit/44991773210bde7aee0561d29a71ca08cf9735fd))
* line up the chat actions with the drawer's edge ([598512e](https://github.com/rasagyavatsal/homeoremedica-android/commit/598512ea68641c08562bee9cb2644b2c20943e7f))
* show readable bar icons over the full-screen sign-in page ([7bc2b25](https://github.com/rasagyavatsal/homeoremedica-android/commit/7bc2b253316bbb974653f83274d4b7bcea1a38d5))

## [3.9.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.8.0...v3.9.0) (2026-11-27)


### Features

* allow up to 100 symptoms in case review ([ede70da](https://github.com/rasagyavatsal/homeoremedica-android/commit/ede70dafdd1c90f46c24c0750d3589e146a65f14))
* answer a case without reviewing its symptoms and diseases ([ece439e](https://github.com/rasagyavatsal/homeoremedica-android/commit/ece439ede953dac5b47de332212054a0f21fba21))
* ask questions without a symptoms list ([e3013aa](https://github.com/rasagyavatsal/homeoremedica-android/commit/e3013aae3ad2b3481625ec46de90317c14ba875e))
* ask questions without reviewing or sorting them first ([65853f3](https://github.com/rasagyavatsal/homeoremedica-android/commit/65853f37b45b49d876f08bc38ffd383e15f808dd))
* ask questions without sorting them first ([1211771](https://github.com/rasagyavatsal/homeoremedica-android/commit/12117712ce5b0c482fdfa1592dc3533dd202588f))
* ask users to update when the server no longer serves their build ([9381c35](https://github.com/rasagyavatsal/homeoremedica-android/commit/9381c3584fe784933cb479cb75fed0202d9eaa5c)), closes [#32](https://github.com/rasagyavatsal/homeoremedica-android/issues/32)


### Bug Fixes

* say a reply is being written when there are no passages ([496d2b3](https://github.com/rasagyavatsal/homeoremedica-android/commit/496d2b3f72e0e477b0227fdbe293a9f14bbdd03f))

## [3.8.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.7.1...v3.8.0) (2026-11-23)


### Features

* ask off-topic questions without searching the books ([4992a46](https://github.com/rasagyavatsal/homeoremedica-android/commit/4992a46b9ab95ede19c3a0640c468c6e42aca4c2))


### Bug Fixes

* fail e2e.sh when the device drops mid-run ([9822973](https://github.com/rasagyavatsal/homeoremedica-android/commit/9822973590b37e18ebd581bea86a7f28a3e26e54)), closes [#28](https://github.com/rasagyavatsal/homeoremedica-android/issues/28)

## [3.7.1](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.7.0...v3.7.1) (2026-11-15)


### Bug Fixes

* center the H in the Play store icon ([3495ad2](https://github.com/rasagyavatsal/homeoremedica-android/commit/3495ad2af84851c496fe5f5242c0e956820e60d8))

## [3.7.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.6.0...v3.7.0) (2026-11-15)


### Features

* drop the underline from the name ([277f43e](https://github.com/rasagyavatsal/homeoremedica-android/commit/277f43e228791693098a4a2081faf4eebad90002))
* greet an empty chat for the time of day, written out like the name ([866c189](https://github.com/rasagyavatsal/homeoremedica-android/commit/866c189a2079b696c376053267393d371c507483))
* remove the drifting glows behind the greeting ([48f09ac](https://github.com/rasagyavatsal/homeoremedica-android/commit/48f09ac2a9a8e6880159a81974c5b9a6b9582d57))
* remove the logo and the drop animations, leaving the name ([bee23ee](https://github.com/rasagyavatsal/homeoremedica-android/commit/bee23ee0d4284e8b26d978f096e6437e790f7990))
* set the greeting in Instrument Serif, write it out one line at a time, and drop the example questions ([f6e0201](https://github.com/rasagyavatsal/homeoremedica-android/commit/f6e02011d2a244710fd20ba6db07e59589b16b73))
* set the name in Instrument Serif and write it out with a pen stroke ([1fac3b8](https://github.com/rasagyavatsal/homeoremedica-android/commit/1fac3b8d566b4703881647bff04c899708537448))
* use an open materia medica with a pressed flower as the logo ([988f756](https://github.com/rasagyavatsal/homeoremedica-android/commit/988f7563ed9aa66e2fa991eccf9e449edc971f91))
* use the wordmark's italic H as the launcher icon ([dde1b18](https://github.com/rasagyavatsal/homeoremedica-android/commit/dde1b181188bfd35fc2a0cf19e149a9d773d7a93))
* write out the name and a time-of-day greeting in Instrument Serif ([7d3b7f8](https://github.com/rasagyavatsal/homeoremedica-android/commit/7d3b7f85ded0780494408deddf29ea0a05c4b796))
* write out the whole name on a launch screen when the app opens ([55a3b4d](https://github.com/rasagyavatsal/homeoremedica-android/commit/55a3b4d89441d9dbcd4f6027281d803d27035809))


### Bug Fixes

* show the practitioner notice after the launch screen finishes ([0debd1d](https://github.com/rasagyavatsal/homeoremedica-android/commit/0debd1ddb4cec63c1639220c3a65d5b4302c5d8c))

## [3.6.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.5.1...v3.6.0) (2026-11-14)


### Features

* animate the drop logo and tidy the chat screens ([1e98ddb](https://github.com/rasagyavatsal/homeoremedica-android/commit/1e98ddbd488f416c4d77213a8d9924fb0360105c))
* change the hero text to 'AI for homeopathy' ([2609260](https://github.com/rasagyavatsal/homeoremedica-android/commit/260926012064c00bdcb68629fb7a169e643df2ec))
* drop the legal pages' footer links and give tablets the back arrow bar ([58e8c05](https://github.com/rasagyavatsal/homeoremedica-android/commit/58e8c055284d892945225aa73f2a7abf74249034))
* fill the empty phone screens with the drop filling up ([fc5d351](https://github.com/rasagyavatsal/homeoremedica-android/commit/fc5d35183a8e29cb02b902dd1ff196bdab93ef1f))
* fold long questions to eight lines ([cbf98fe](https://github.com/rasagyavatsal/homeoremedica-android/commit/cbf98fe553343afc4803ba74b7fdaba097294f8f))
* show references as one row that opens their passages ([c502e04](https://github.com/rasagyavatsal/homeoremedica-android/commit/c502e04d988ec12814affd24e2558580f617a2f8))
* show the drop with its ring sweeping round while an answer loads ([88d82b0](https://github.com/rasagyavatsal/homeoremedica-android/commit/88d82b02a425c2cf587d1f2d435e7b34d7b0c5c4))
* tap the drop four times, as in succussion, while an answer loads ([4d9d4e7](https://github.com/rasagyavatsal/homeoremedica-android/commit/4d9d4e7e8d7fa6ca7055d0c0ea8238a304c78ba5))


### Bug Fixes

* give the tablet panel's passage arrows a row of their own under the passage ([54ac9df](https://github.com/rasagyavatsal/homeoremedica-android/commit/54ac9dfbd50363488db65e6f2315fdcfe803520a))
* keep an expanded question foldable after the screen is recreated ([a283885](https://github.com/rasagyavatsal/homeoremedica-android/commit/a2838854c142de19b0ad2df6f8e653962c76f194))
* let tablets step through an answer's passages from the sources panel ([89f86c2](https://github.com/rasagyavatsal/homeoremedica-android/commit/89f86c29b855c98380bac33ad9fbab5f5c3d288f))
* link citations followed by a colon and citation ranges ([675d675](https://github.com/rasagyavatsal/homeoremedica-android/commit/675d675e5f224e7dcaa336f9242528a04cf7da62))

## [3.5.1](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.5.0...v3.5.1) (2026-11-13)


### Bug Fixes

* keep the Google web client ID in release builds ([af09784](https://github.com/rasagyavatsal/homeoremedica-android/commit/af09784a300041f8024ebc8948c8743d74369d79))
* keep the Google web client ID in release builds ([cafa03d](https://github.com/rasagyavatsal/homeoremedica-android/commit/cafa03d4ce68bcea90a81e9d08d4cdcdbec489ed))

## [3.5.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.4.0...v3.5.0) (2026-11-13)


### Features

* delete chats from a long-press menu with a soft green undo notice ([a72ded1](https://github.com/rasagyavatsal/homeoremedica-android/commit/a72ded1e484f2efae04f593a35c1d1096c3d81de))
* open a small menu instead of a sheet to delete a chat ([c110f95](https://github.com/rasagyavatsal/homeoremedica-android/commit/c110f95f42a0196ccab95d2ef8f20c731cc6722e))
* show phone notices as a soft green snackbar ([9c112a4](https://github.com/rasagyavatsal/homeoremedica-android/commit/9c112a4c9f448828d6c02ca28821e5841cb3db76))


### Bug Fixes

* give each chat deletion's notice its full eight seconds ([54d20a7](https://github.com/rasagyavatsal/homeoremedica-android/commit/54d20a7b07c6f7ee7ccd56e411f62c5a8720419a))
* keep the phone's case review sheet open while typing ([60b2e44](https://github.com/rasagyavatsal/homeoremedica-android/commit/60b2e44a0b6bfed59f893f6dfcbb2a89247e95f0)), closes [#11](https://github.com/rasagyavatsal/homeoremedica-android/issues/11)
* raise source passage text to 15sp ([1c8b260](https://github.com/rasagyavatsal/homeoremedica-android/commit/1c8b2609a4b29adccf9c58fcb75d30d662e36fdc)), closes [#13](https://github.com/rasagyavatsal/homeoremedica-android/issues/13)

## [3.4.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.3.0...v3.4.0) (2026-11-13)


### Features

* **android:** bring a phone's sign-in down to the thumb, with filled fields and stacked links ([4cb8f14](https://github.com/rasagyavatsal/HomeoRemedica/commit/4cb8f14bead3e67aa308aedba32707fdb5fb4cc9))
* **android:** enlarge the phone's controls and shorten the message box's hint ([25d08ef](https://github.com/rasagyavatsal/HomeoRemedica/commit/25d08effc38ee889d885dd41005b0df2592a55c5))
* **android:** fill the phone drawer's new chat button and drop its rules ([3588b71](https://github.com/rasagyavatsal/HomeoRemedica/commit/3588b71ec3b22c6725be3e1432e011695d3e515e))
* **android:** give the phone's chat a quiet top bar, a filled question and a pill message box ([1deb24f](https://github.com/rasagyavatsal/HomeoRemedica/commit/1deb24f1ea797a364cb65eb6b5c4d486654cba6d))
* **android:** let the user check a case's symptoms and diseases before it is answered ([2a30ca3](https://github.com/rasagyavatsal/HomeoRemedica/commit/2a30ca3a53bfb9f61b7f355410f3494861f8af96))
* **android:** make the phone's buttons filled pills ([f5e3d0d](https://github.com/rasagyavatsal/HomeoRemedica/commit/f5e3d0db1a585026bdfda9703a372d576a47c39a))
* **android:** name the terms and privacy pages in the phone's top bar ([bc10c2a](https://github.com/rasagyavatsal/HomeoRemedica/commit/bc10c2ac8ada4f27095d80fea394d97f43a8b2ae))
* **android:** open the chat list across a phone's whole screen, with a button to close it ([dc5e49b](https://github.com/rasagyavatsal/HomeoRemedica/commit/dc5e49b206cfa1fcef119bd9419aef314d55e8ca))
* **android:** open the phone's empty chat by the message box with questions to ask ([d175c2f](https://github.com/rasagyavatsal/HomeoRemedica/commit/d175c2ffc914f154ed250a38f74f5fd61108c9a2))
* **android:** put a phone's search atop the chat list and its new chat button by the account ([417106b](https://github.com/rasagyavatsal/HomeoRemedica/commit/417106b0b8379ff82269d8ed8d6bea7bc9b73c22))
* **android:** put an answer's actions under it and list its references in full on phones ([c1bb4d3](https://github.com/rasagyavatsal/HomeoRemedica/commit/c1bb4d3d661a2cacbdba4235d7060355f305670d))
* **android:** review a case in a sheet on phones, with rows that add as they are typed ([19748a5](https://github.com/rasagyavatsal/HomeoRemedica/commit/19748a5a2459bbbf4d00dd6c0784172d1c6937f0))
* review a case's diseases too, and give the Android app a phone layout ([f98a5ef](https://github.com/rasagyavatsal/HomeoRemedica/commit/f98a5ef8154ee7b7d25f364db19b5a5bc2959a0c))
* **server:** compact long chats inside /api/chat ([#83](https://github.com/rasagyavatsal/HomeoRemedica/issues/83)) ([baf6d69](https://github.com/rasagyavatsal/HomeoRemedica/commit/baf6d69f1ac495498edac949817e5bbb726d4c5e))


### Bug Fixes

* **android:** keep a half-typed symptom or disease when the phone rotates ([3985a3b](https://github.com/rasagyavatsal/HomeoRemedica/commit/3985a3bc702f94c04c18243475b52e8c63a233fc))
* **android:** keep the welcome glow inside its bounds on phones ([144ad1d](https://github.com/rasagyavatsal/HomeoRemedica/commit/144ad1db995899511af618f25c547fcd9d7bd110))

## [3.3.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.2.1...v3.3.0) (2026-11-06)


### Features

* **android:** answer sending, rating and choices with haptic feedback ([f35455d](https://github.com/rasagyavatsal/HomeoRemedica/commit/f35455d281ff7200b1a7de1b8eef2ae1b6865194))
* **android:** ask for feedback on an answer in a bottom sheet on phones ([216845d](https://github.com/rasagyavatsal/HomeoRemedica/commit/216845d96223200e30d11484034ea0496934db59))
* **android:** delete chats from a long press, with undo ([7c06bef](https://github.com/rasagyavatsal/HomeoRemedica/commit/7c06bef231714448e0724f4f1e840f7941f0205e))
* **android:** drag the chat list open and closed on phones ([ad77c9f](https://github.com/rasagyavatsal/HomeoRemedica/commit/ad77c9fbfe2e1ad9016043f1c52987bacacd55aa))
* **android:** gather an answer's actions in a sheet on phones, with share ([c3e591e](https://github.com/rasagyavatsal/HomeoRemedica/commit/c3e591e5d7600538bdc76fa768d9031d84f7c437))
* **android:** give controls finger-sized touch targets on phones ([2bc983b](https://github.com/rasagyavatsal/HomeoRemedica/commit/2bc983bb70ed6202b7ecea56aebe1298eb2f695a))
* **android:** list an answer's references in a row that scrolls sideways on phones ([976f48c](https://github.com/rasagyavatsal/HomeoRemedica/commit/976f48c70213dc0367c6ac5dc06c493ed14076c3))
* **android:** open the account in a bottom sheet with the theme on phones ([69f2429](https://github.com/rasagyavatsal/HomeoRemedica/commit/69f24295ff95dc841e059b57f4d3bdf56dedf871))
* **android:** show cited passages in a bottom sheet on phones ([26ac60e](https://github.com/rasagyavatsal/HomeoRemedica/commit/26ac60ec1225ccc01aba83c1eca3d56b06d909c5))
* **android:** show dialogs as bottom sheets and sign-in as a page on phones ([7f177ad](https://github.com/rasagyavatsal/HomeoRemedica/commit/7f177ad80baf5fec7e9a5791f610267a74fb6f85))
* **android:** start a new chat from the top bar on phones ([91cac96](https://github.com/rasagyavatsal/HomeoRemedica/commit/91cac96e9941f052b36f5baf4618b584bc1c5c65))


### Bug Fixes

* **android:** always say the account was deleted ([6b59b25](https://github.com/rasagyavatsal/HomeoRemedica/commit/6b59b258b1e42486cfe5a0d7bb225686d87a30b8))

## [3.2.1](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.2.0...v3.2.1) (2026-11-06)


### Bug Fixes

* **android:** keep the notice toast above the composer ([676c99d](https://github.com/rasagyavatsal/HomeoRemedica/commit/676c99d06d01200c0a97e671d9d2318fd9cdb943))

## [3.2.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.1.0...v3.2.0) (2026-11-04)


### Features

* add the account menu with the legal links and the version ([eb931fe](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/eb931fe79756c7375b917a0f28f8e570e234c35f))
* add the chats drawer with new chat, search, date groups and delete ([65cdee0](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/65cdee0efc3ecac653d8b11a552a4cf63329b708))
* add the Privacy Policy and Terms of Use ([238a602](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/238a602735bd72a304cc56b4e33a167a5fc954b9))
* adopt the web app's design tokens and potency drop logo ([bd4136d](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/bd4136da67a67f4c61154e5a1ca42c63c045c5e3))
* rate answers, with reasons and a comment, and their passages ([40c3223](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/40c3223f6214c3946798706d767c6e7bff1c6b96))
* save up to 50 chats on the device and reopen the last one ([5a72ec9](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/5a72ec9dc6e5d504244d670205d0fbd3209b258e))
* show the practitioners-only notice on first launch ([20ead52](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/20ead52b4f8e159a7e7b40e01b29629d95b87876))
* sign in with email or Google, sign up, reset the password and verify the email ([57ddf39](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/57ddf394039d90d4e59006cbe020f233429ef0a2))
* sign out and delete the account ([a39e0ce](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/a39e0cee478ac8be8e34d0d6dcec0e60351dbaef))
* switch between the system, light and dark themes ([31ef6e4](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/31ef6e43c6a9fe9591823f940dc588ace1be1d46))
* sync chats through the account once its email is verified ([d3c94f4](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/d3c94f4e451421e2ddc2e5f5c2309900177980f8))

## [3.1.0](https://github.com/rasagyavatsal/homeoremedica-android/compare/v3.0.0...v3.1.0) (2026-11-04)


### Features

* compact chats and send their summary with questions ([739ac46](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/739ac46ac89e09d2887bc30b25041bd2127b10a9))
* compact long chats before the next question ([840d152](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/840d152458b53e6ba02cab5d8184a7603f05b8bd))
* label what an answer is waiting on ([bd494e8](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/bd494e8ad75d69572d91e816e31fe72762208d38))
* limit questions to 4,000 characters with a counter ([d5778cd](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/d5778cddd105bf6502705a53c1418902621332ef))
* remove the disclaimer and the /clear, /quit and /exit commands ([dd84e89](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/dd84e8979d2ecbb7b614976d4921d4a945700cd2))
* show rate limits and failures with the web app's messages ([9530771](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/9530771a7c4121ccf2b96450f043d7ab2e6d6db2))
* show reference cards that open one passage at a time ([9f90630](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/9f90630c487fd729cfb0df39e2753e980fb7fd82))
* stop and retry answers ([22cb9a7](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/22cb9a725b695748c45b1594a207c107a2339179))
* welcome new chats with the animated tagline ([85ff1e1](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/85ff1e126194277afbf5006cb634f147c44e2164))


### Bug Fixes

* abort a request as soon as its coroutine is cancelled ([3c02a59](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/3c02a59d02e67688cd3d84268c33f40d8ca1bbec))
* show the stopped note under the answer text, before its references ([a9bed7c](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/a9bed7c8a9618491d9f0882767575f4975714df4))

## [3.0.0](https://github.com/rasagyavatsal/HomeoRemedica-android/releases/tag/v3.0.0) (2026-11-04)


### Features

* add a button to report answers by email ([f739797](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/f7397972c09935827b63e0d221ed2537bb9ddbc1))
* add the chat screen with the web app's layout ([96607b6](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/96607b684c926a70eb563c69486d6b895d885a79))
* add the chat view model and session-scoped conversation store ([95b71b7](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/95b71b78c98057bc54bbd7843f104ac8ba3b9d8c))
* add the HomeoRemedica API client with streamed answers ([8b08d02](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/8b08d022b6f94a8542c9caa2899c746595eb680e))
* add the web app's design system in Compose ([f2da4ef](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/f2da4efca23f3e493a8e91473118c9870f9de119))
* link numbered citations to their sources ([b1540e8](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/b1540e804b45bb8dbc7fc45b3cc3a867be9aa2af))
* parse answers as CommonMark without raw HTML ([da8af7b](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/da8af7b69608f9ff8420b588a98dd31762411a1c))
* render answers with citation chips, sources and copy ([cf736a9](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/cf736a977ee001c659247207f62026b9f82bf053))


### Bug Fixes

* link adjacent citation labels such as [1][2] ([6bb7c42](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/6bb7c429b65786a8a8aa0cf3d5d26e77460a0ee2))


### Miscellaneous Chores

* release 3.0.0 with a new Play store listing ([92c8976](https://github.com/rasagyavatsal/HomeoRemedica-android/commit/92c897667eff169d7549a2a8fcc658a76b86b418))
