# suhel AI — Android starter project

এটি একটি Android Studio/Kotlin/Jetpack Compose প্রজেক্ট। এটি APK নয়; Android Studio দিয়ে Build APK করতে হবে।

## দরকার
- Android Studio (কম্পিউটার/ল্যাপটপে) এবং Android SDK 35
- ইন্টারনেট
- Google AI Studio API key: https://aistudio.google.com/apikey

## APK বানানোর ধাপ
1. ZIP ফাইলটি Extract করুন।
2. Android Studio → Open → `suhel_ai_android` ফোল্ডারটি খুলুন।
3. Gradle sync শেষ হওয়া পর্যন্ত অপেক্ষা করুন।
4. Build → Build Bundle(s) / APK(s) → Build APK(s) চাপুন।
5. `app/build/outputs/apk/debug/app-debug.apk` ফাইলে APK পাবেন।
6. APK ফোনে পাঠিয়ে ইনস্টল করুন। Android চাইলে “Install unknown apps” অনুমতি দিন।

## API key নিরাপত্তা
এই প্রাথমিক সংস্করণে API key অ্যাপের ভেতরে এমবেড করা হয় না, তবে ফোনের অ্যাপ থেকে সরাসরি Gemini API-তে পাঠানো হয়। ব্যক্তিগত/উৎপাদন অ্যাপে এটি সর্বোত্তম নিরাপত্তা নয়। APK অন্যদের দিলে তারা API key অপব্যবহার করতে পারে। পাবলিক অ্যাপের জন্য Firebase AI Logic বা নিজস্ব server-side proxy ব্যবহার করুন। API key কাউকে পাঠাবেন না।

## নোট
- এই সংস্করণে একবারে একটি user prompt পাঠানো হয়; chat history-র আগের context মডেলে পাঠানো হয় না।
- API model/availability/limits Google পরিবর্তন করতে পারে।
- Google AI Studio-তে বর্তমান উপলভ্য মডেল ও Free Tier যাচাই করুন।
