# HeathyApp / IronFit

Ứng dụng Android hỗ trợ tập luyện cá nhân hoá, theo dõi tiến trình và trò chuyện với AI coach. Dự án được xây dựng bằng Kotlin + Jetpack Compose, lưu dữ liệu cục bộ với Room, đồng bộ lên Firebase và tích hợp AI qua Anthropic API.

## Tổng quan

IronFit hướng tới một flow hoàn chỉnh cho người dùng fitness:

- đăng ký / đăng nhập tài khoản
- onboarding để tạo hồ sơ sức khoẻ ban đầu
- xem dashboard tổng quan luyện tập
- tra cứu thư viện bài tập có GIF minh hoạ
- tạo lịch tập theo ngày
- ghi log buổi tập, rest timer và personal record
- tính BMI, body fat, TDEE và macro
- theo dõi cân nặng, lịch sử tập và thành tích
- cập nhật hồ sơ, tuỳ chọn giao diện và đồng bộ cloud
- chat với AI coach để hỏi kỹ thuật hoặc xin gợi ý lịch tập

## Tính năng chính

### 1. Xác thực và hồ sơ người dùng

- Đăng nhập, đăng ký, quên mật khẩu bằng Firebase Authentication.
- Khi đăng ký, app tạo hồ sơ người dùng ở cả Firestore và Realtime Database.
- Khi đăng nhập, dữ liệu local sẽ được chuẩn bị lại theo `uid` để tránh lẫn dữ liệu giữa nhiều tài khoản trên cùng thiết bị.

### 2. Onboarding cá nhân hoá

- Thu thập thông tin cơ bản như tên, giới tính, tuổi, chiều cao, cân nặng, mục tiêu và số buổi tập mỗi tuần.
- Tự tính BMI và TDEE ban đầu.
- Lưu dữ liệu vào Room và đồng bộ lên Firebase.

### 3. Home dashboard

- Hiển thị lời chào cá nhân hoá, cân nặng hiện tại, BMI, body fat.
- Thống kê số buổi tập tuần này, calories và streak.
- Hiển thị quick actions tới workout planner, calculator, progress và AI chat.
- Tạo sẵn một kế hoạch tập mặc định nếu người dùng chưa có lịch.

### 4. Thư viện bài tập

- Seed sẵn danh sách bài tập vào Room khi app chạy lần đầu.
- Tìm kiếm theo tên tiếng Anh hoặc tiếng Việt.
- Lọc theo nhóm cơ, cấp độ và dụng cụ.
- Bookmark bài tập yêu thích.
- Xem chi tiết bài tập và chuyển nhanh sang planner hoặc AI chat.

### 5. Workout planner

- Tạo và quản lý lịch tập theo từng ngày trong tuần.
- Thêm bài tập từ thư viện vào từng ngày.
- Chỉnh focus area của từng ngày.
- Sắp xếp lại hoặc xoá bài tập trong plan.
- Đồng bộ plan lên Firebase Realtime Database.

### 6. Workout session

- Theo dõi một buổi tập đang diễn ra.
- Ghi set với khối lượng, số reps và thời gian nghỉ.
- Có rest timer giữa các set.
- Tự tính total volume của buổi tập.
- Tự phát hiện personal record mới và lưu vào local database.

### 7. Calculator

- BMI calculator
- Body fat calculator
- TDEE / BMR calculator
- Macro calculator theo mục tiêu
- Có thể lưu kết quả trực tiếp vào hồ sơ người dùng

### 8. Progress tracking

- Log cân nặng định kỳ.
- Lưu và hiển thị lịch sử cân nặng tối đa 90 mốc gần nhất.
- Theo dõi workout history, personal records và achievements.
- Tính streak luyện tập dựa trên dữ liệu buổi tập đã lưu.

### 9. AI Coach

- Chat với AI coach bằng tiếng Việt.
- Hỗ trợ ngữ cảnh theo bài tập đang xem để hỏi kỹ thuật, lỗi thường gặp hoặc bài thay thế.
- Lưu lịch sử hội thoại vào Room.
- Đồng bộ chat history lên Firebase.

### 10. Profile và settings

- Chỉnh sửa hồ sơ cá nhân.
- Bật/tắt gym mode.
- Đổi hệ đơn vị, thông báo và ngôn ngữ trong DataStore.
- Đồng bộ hồ sơ local với Realtime Database.

### 11. Background sync và reminder

- `WorkoutReminderWorker` nhắc tập lúc 18:00 mỗi ngày nếu hôm đó chưa có buổi tập.
- `SyncWorker` chạy định kỳ mỗi 15 phút khi có mạng để đẩy dữ liệu pending lên Firebase.
- Firebase Realtime Database được bật offline persistence trong `Application`.

## Công nghệ sử dụng

- Kotlin 2.0
- Jetpack Compose + Material 3
- Navigation Compose
- Hilt
- Room
- DataStore Preferences
- WorkManager
- Firebase Authentication
- Firebase Firestore
- Firebase Realtime Database
- Retrofit + OkHttp + Gson
- Anthropic Messages API
- Coil GIF
- MPAndroidChart
- Lottie

## Kiến trúc dự án

Codebase được tổ chức gần theo hướng `presentation -> domain -> data`:

- `presentation/`: màn hình Compose và ViewModel cho từng feature
- `domain/usecase/`: use case tính toán như BMI, body fat, TDEE và generate plan
- `data/repository/`: nghiệp vụ truy cập local/cloud/AI
- `data/local/`: Room database, DAO, entity
- `data/model/`: model dùng trong app
- `data/remote/`: API service và DTO cho Anthropic
- `di/`: Hilt modules
- `ui/`: navigation, theme, reusable components
- `worker/`: WorkManager jobs cho sync và reminder

## Cấu trúc nổi bật

```text
app/src/main/java/com/example/fitapp
|-- data
|   |-- local
|   |-- model
|   |-- remote
|   `-- repository
|-- di
|-- domain/usecase
|-- presentation
|   |-- ai_chat
|   |-- auth
|   |-- calculator
|   |-- exercise
|   |-- home
|   |-- onboarding
|   |-- profile
|   |-- progress
|   |-- workout
|   `-- workout_planner
|-- ui
|   |-- components
|   |-- navigation
|   `-- theme
`-- worker
```

## Local data và cloud sync

### Dữ liệu local với Room

App hiện lưu các nhóm dữ liệu sau:

- `users`
- `exercises`
- `body_metrics`
- `workout_plans`
- `workout_sessions`
- `personal_records`
- `chat_messages`

### Đồng bộ lên Firebase Realtime Database

Các node chính đang được app sử dụng:

- `users/{uid}/profile`
- `users/{uid}/weightHistory`
- `users/{uid}/bodyMetrics`
- `users/{uid}/workoutPlans`
- `users/{uid}/workoutSessions`
- `users/{uid}/personalRecords`
- `users/{uid}/bookmarkedExerciseIds`
- `users/{uid}/chatMessages`

File mẫu rule hiện có tại [`firebase-realtime-rules.json`](firebase-realtime-rules.json).

## Yêu cầu môi trường

- Android Studio bản mới có hỗ trợ Kotlin 2 / Compose
- Android SDK compile 35
- `minSdk 26`
- Firebase project đã bật:
  - Authentication với Email/Password
  - Realtime Database
  - Firestore
- Anthropic API key để dùng AI chat

## Cài đặt và chạy dự án

### 1. Clone source

```bash
git clone https://github.com/HuyPhan2911/HeathyApp.git
cd HeathyApp
```

### 2. Cấu hình Firebase

- Tạo project Firebase của bạn.
- Thêm Android app với package name `com.example.fitapp`.
- Tải `google-services.json` và đặt vào thư mục `app/`.
- Bật Email/Password trong Firebase Authentication.
- Tạo Realtime Database và áp rules từ file `firebase-realtime-rules.json`.

### 3. Cấu hình `local.properties`

Thêm các giá trị sau vào `local.properties`:

```properties
sdk.dir=YOUR_ANDROID_SDK_PATH
ANTHROPIC_API_KEY=your_anthropic_api_key
FIREBASE_DATABASE_URL=https://your-project-id-default-rtdb.asia-southeast1.firebasedatabase.app
```

Ghi chú:

- `ANTHROPIC_API_KEY` được build vào `BuildConfig`.
- Nếu không cấu hình `FIREBASE_DATABASE_URL`, app sẽ dùng URL mặc định đang có trong `app/build.gradle.kts`.

### 4. Mở project và chạy

- Mở project trong Android Studio.
- Sync Gradle.
- Chạy app trên emulator hoặc thiết bị thật có Android 8.0+.

Bạn cũng có thể build bằng Gradle wrapper:

```bash
./gradlew assembleDebug
```

Trên Windows:

```powershell
.\gradlew.bat assembleDebug
```

## Luồng sử dụng gợi ý

1. Đăng ký tài khoản mới.
2. Hoàn thành onboarding để tạo hồ sơ ban đầu.
3. Vào `Exercise Library` để xem và bookmark bài tập.
4. Thêm bài tập vào `Workout Planner`.
5. Bắt đầu một `Workout Session` và log các set.
6. Vào `Progress` để lưu cân nặng và xem tiến trình.
7. Dùng `AI Chat` để hỏi kỹ thuật hoặc xin gợi ý lịch tập.

## Một số file quan trọng

- [`app/build.gradle.kts`](app/build.gradle.kts): cấu hình app module, BuildConfig và dependencies
- [`app/src/main/java/com/example/fitapp/di/AppModules.kt`](app/src/main/java/com/example/fitapp/di/AppModules.kt): Hilt modules cho Firebase, Room, network và use cases
- [`app/src/main/java/com/example/fitapp/ui/navigation/NavGraph.kt`](app/src/main/java/com/example/fitapp/ui/navigation/NavGraph.kt): luồng điều hướng chính
- [`app/src/main/java/com/example/fitapp/data/local/AppDatabase.kt`](app/src/main/java/com/example/fitapp/data/local/AppDatabase.kt): Room database
- [`app/src/main/java/com/example/fitapp/data/repository/SyncRepository.kt`](app/src/main/java/com/example/fitapp/data/repository/SyncRepository.kt): logic sync local <-> Firebase
- [`app/src/main/java/com/example/fitapp/data/repository/AIRepository.kt`](app/src/main/java/com/example/fitapp/data/repository/AIRepository.kt): tích hợp AI coach

## Hướng phát triển tiếp theo

- Thêm test cho ViewModel và repository
- Cải thiện session flow để dùng đúng bài tập từ workout plan thay vì placeholder
- Thêm ảnh chụp màn hình cho README
- Chuẩn hoá nội dung đa ngôn ngữ và dữ liệu seed
- Tách rõ hơn offline-first sync conflict handling

## Tác giả

Phát triển bởi Huy Phan.
