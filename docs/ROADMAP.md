# Lộ trình

Những gì mã nguồn còn thiếu, vì sao quan trọng, và trạng thái: xong (tên nhánh), đang làm, hoặc
chưa làm (lý do, kế hoạch một dòng). Trạng thái đổi trong chính nhánh làm việc đó.

## Kiến trúc

| Mục | Vì sao | Trạng thái |
|---|---|---|
| Tách `data`, `domain`, `ui/<tính năng>` | Màn hình cũ gọi thẳng Firebase, không kiểm thử được | xong (`refactor/networking-repository-layer` và các nhánh `feat/*-backend`) |
| Tài liệu kiến trúc và bảng so sánh | Quy tắc không ghi ra thì không giữ được | xong (`docs/architecture`) |
| `ui` không biết tới `data.api` (`AppError`, `ResultCallback`) | Đổi tầng mạng không được kéo theo màn hình | xong (`refactor/result-boundary`) |
| Hilt thay `AppContainer` | Mỗi ViewModel đang phải có hàm tạo viết tay trong Activity | xong (`refactor/hilt`) |
| ViewModel cho mọi màn hình, `SavedStateHandle` | Còn màn hình tự quyết định trong Activity; khóa chống đặt trùng mất khi hệ thống tắt app | xong (`refactor/hilt`) |
| Một lớp `Navigator` | `new Intent` nằm rải rác, tên extra lặp lại | xong (`refactor/navigator`) |
| ViewBinding | `findViewById` sai id chỉ lộ ra khi chạy | xong, `refactor/view-binding` |
| Chia nhỏ màn hình lớn | `ProductEditActivity`, `CheckoutActivity` ôm nhiều việc | xong: `refactor/split-form-screens` |
| Kiểm tra quy tắc tự động (ArchUnit, lint baseline) | Quy tắc phải tự báo khi bị phá | xong `test/architecture-rules`, `build/lint-baseline` |
| Kích thước trong resources | Cỡ chữ, khoảng cách viết số thẳng trong từng layout | xong `refactor/dimension-resources` |

## Thư viện nền

| Mục | Vì sao | Trạng thái |
|---|---|---|
| Gradle 8.11, AGP 8.10, SDK 36, version catalog | Bản cũ không còn được hỗ trợ | xong (`chore/gradle-agp-upgrade`) |
| Bỏ Firebase | Quyền và tổng tiền phải do máy chủ quyết định | xong (`chore/remove-firebase`) |
| Material Components | CardView riêng lẻ, chưa có theme Material | xong `refactor/material-theme` |
| `ListAdapter` cho mọi danh sách | Ba adapter còn vẽ lại cả danh sách | xong, `refactor/list-adapter` |
| Flavour `dev` và `prod` | Bản thử và bản thật cần cài song song, địa chỉ riêng | xong `build/dev-prod-flavours` |
| AGP 9, Gradle 9 | Hilt từ 2.59 trở đi cần AGP 9 | chưa làm: đổi lớn, nên làm riêng; test màn hình giờ đã có để đỡ lưng |

## Bảo mật

| Mục | Vì sao | Trạng thái |
|---|---|---|
| Token mã hóa bằng Keystore, không nằm trong bản sao lưu | Lộ token là lộ tài khoản | xong (`refactor/networking-repository-layer`) |
| Bản release bắt buộc https | Tránh gửi mật khẩu dạng rõ | xong (`fix/release-transport-security`) |
| Chặn log lộ token | Log mạng khi debug không được in header | xong `feat/diagnostics` |
| Khóa API Firebase cũ còn trong lịch sử git | Dự án Firebase cũ vẫn có thể bị gọi | chưa làm: chủ dự án phải khóa trong Google Cloud |

## Kiểm thử

| Mục | Vì sao | Trạng thái |
|---|---|---|
| Test repository, ViewModel và quy tắc | Trước đó chỉ có một bài mẫu | xong `test/view-models` |
| Test hợp đồng với backend thật | App và API dễ lệch nhau | xong (`test/backend-contract`) |
| Chạy mọi màn hình trên JVM bằng Robolectric | Lỗi bố cục và lỗi mở màn hình không ai thấy | xong `test/screens` |
| Test màn hình trên thiết bị | Robolectric không thay được máy thật: bàn phím, cử chỉ, phần cứng | chưa làm: cần máy ảo; kế hoạch: chạy lại `ScreenFlowTest` bằng Espresso |
| Contract test cho yêu thích, đánh giá, khách hàng, số liệu, quên mật khẩu, xóa tài khoản | Backend đổi thì biết ngay ứng dụng còn khớp không | xong (`test/contract-new-features`) |

## Hiệu năng

| Mục | Vì sao | Trạng thái |
|---|---|---|
| Phân trang danh sách | Bản cũ tải toàn bộ sản phẩm | xong (`feat/products-backend`) |
| Rút gọn mã và tài nguyên bản release (R8) | APK nhỏ hơn, khó đọc ngược hơn | xong `build/release-shrinking` |
| Không tải lại danh sách máy khi chưa có gì đổi | Mỗi lần quay về trang chủ là tải lại nguyên danh sách | xong `perf/http-cache`: vẫn hỏi máy chủ mỗi lần, máy chủ trả 304 khi không đổi |

## Trải nghiệm

| Mục | Vì sao | Trạng thái |
|---|---|---|
| Trạng thái đang tải, rỗng, lỗi | Màn hình cũ đứng im khi mất mạng | xong ở các danh sách (các nhánh `feat/*-backend`) |
| Tiếng Anh | Chuỗi còn viết thẳng trong layout | xong: `refactor/string-resources` |
| Yêu thích: trái tim trên thẻ sản phẩm trước đây chỉ là hình | Khách bấm mà không có gì xảy ra | xong (`feat/favourites`) |
| Đánh giá sản phẩm | API đã có, app chưa dùng | xong (`feat/reviews`) |
| Đổi mật khẩu, xóa tài khoản | API đã có, app chưa có màn hình | xong `feat/account-security` |
| Lọc theo khoảng giá và máy đang giảm giá | Khách mua theo túi tiền; API đã có | xong `feat/sale-filter` |
| Máy tương tự dưới trang sản phẩm | API đã có; máy hết hàng là khách không còn đường đi tiếp | xong `feat/related-products` |
| Sắp xếp danh sách | API đã có | xong `feat/product-sorting` |
| Danh sách khách hàng cho admin, đơn của từng khách | Nút cũ không mở gì | xong (`feat/admin-customers`) |
| Khóa tài khoản khách cho admin | Khách phá đơn thì cửa hàng không có cách chặn; app cũng báo "lỗi lạ" khi tài khoản bị khóa đăng nhập | xong `feat/block-customers` |
| Ẩn sản phẩm khỏi cửa hàng, soạn trước khi bán | Muốn ngừng bán một thời gian thì chỉ có cách xóa hẳn | xong `feat/hidden-products` |
| Quản lý đọc đánh giá của máy đang ẩn | Cửa hàng không hiện nữa, nhưng khách cũ vẫn có thể đang chờ trả lời | xong `feat/hidden-product-reviews` |
| Số liệu bán hàng cho admin | Admin phải tự cộng từ danh sách đơn | xong (`feat/admin-stats`) |
| Mô tả ảnh cho trình đọc màn hình, cỡ chữ theo sp | Người khiếm thị và người phóng chữ không dùng được | xong `feat/accessibility` |
| Giá trước khi giảm trên thẻ, trang sản phẩm và form của admin | API đã có, app chưa hiện nên khách không biết máy đang giảm giá | xong `feat/sale-price` |
| Mã giảm giá khi đặt hàng | API đã có, khách chưa có chỗ nhập mã | xong `feat/discount-codes` |
| Quản lý mã giảm giá cho admin | Không có màn hình thì phải gọi API bằng tay để tạo mã | xong `feat/admin-discounts`: danh sách, tạo mã, tắt và bật |
| Sửa hạn mức của mã giảm giá đã tạo | API cho sửa ngày, số lượt, mức tối thiểu | xong `feat/edit-discounts`; thêm mã mỗi tài khoản dùng một lần |
| Đổi email đăng nhập | Khách mất hộp thư cũ thì không đặt lại được mật khẩu; API đã có | xong `feat/change-email` |
| Quên mật khẩu | Khách mất mật khẩu là mất tài khoản | xong `feat/password-reset` |
| Thanh toán trực tuyến, thông báo đẩy | Hiện chỉ có tiền mặt khi nhận hàng | chưa làm: cần tài khoản cổng thanh toán và dịch vụ đẩy |
| Nhiều ảnh cho một sản phẩm | Khách chỉ xem được một ảnh; API mới cho thêm 8 ảnh | xong (`feat/product-gallery`) |
| Số đánh giá theo từng mức sao, lọc theo sao | Danh sách dài thì khó tìm đánh giá xấu | xong (`feat/review-stars`) |
| Trả lời đánh giá, danh sách đánh giá chờ trả lời | Khách chê mà cửa hàng không có chỗ đáp; admin phải mở từng sản phẩm mới thấy đánh giá mới | xong `feat/review-replies` |
| Sửa người nhận, địa chỉ, ghi chú sau khi đặt | Gõ sai số nhà là phải hủy đơn rồi đặt lại | xong `feat/correct-delivery` |
| Khách không có tài khoản tự hủy đơn | Chỉ còn cách gọi cho cửa hàng, dù đơn chưa xác nhận | xong `feat/guest-cancel` |
| Lịch sử từng bước của đơn cho quản lý | Không biết ai đã xác nhận, ai đã hủy | xong `feat/order-history` |
| Chọn phiên bản của cùng một máy (128 GB, 256 GB…) | Mỗi dung lượng là một sản phẩm rời, khách phải quay ra tìm lại | xong `feat/phone-versions` |
| Báo khi máy hết hàng có lại | Khách gặp máy hết hàng chỉ biết quay lại xem; API đã có | xong `feat/stock-alerts`: email chỉ được gửi khi máy chủ có cấu hình mail |
| Lọc đơn theo ngày, loại khách, sắp xếp cho quản lý | Danh sách dài lên thì chỉ tìm được bằng mã hoặc tên | xong `feat/order-filters` |
| Trả hàng và hoàn tiền | Khách nhận máy lỗi chỉ còn cách gọi điện, cửa hàng không có chỗ ghi | xong `feat/returns` |
| Báo cáo bán hàng theo tháng, năm | Chỉ xem được bảy ngày gần nhất, không biết máy nào bán chạy | xong `feat/sales-report` |
| Lịch sử thay đổi của một sản phẩm | Nhiều người cùng sửa giá và kho mà không biết ai đã sửa gì | xong `feat/product-history` |
| Lọc khách bị khóa; sắp xếp máy theo đánh giá | Khóa xong khó tìm lại để mở; khách muốn xem máy được khen trước | xong `feat/more-filters` |
| Kéo danh sách xuống để tải lại | Muốn xem đơn mới phải thoát ra vào lại | xong `feat/pull-to-refresh` |
| Lưu danh sách đơn ra tệp CSV | Cửa hàng phải chép tay từng đơn sang bảng tính để đối soát | xong `feat/order-export` |
| Chọn ngôn ngữ riêng cho ứng dụng | Người để máy tiếng Anh vẫn có thể muốn đọc tiếng Việt | xong `refactor/string-resources`: trong cài đặt hệ thống từ Android 13 |
| Lọc theo hãng ngay trong danh sách; xoá cả giỏ | Tìm kiếm xong không thu hẹp được theo hãng; bỏ giỏ phải xoá từng dòng | xong `feature/brand-filter-clear-cart` |
| Màn chi tiết một khách cho admin | Chạm vào khách chỉ mở danh sách đơn, không có chỗ xem cách liên hệ và số đã mua | xong `feature/customer-detail` |
| So sánh thông số hai máy | Muốn chọn giữa hai máy phải mở qua lại từng bảng thông số | xong `feature/compare-phones` |
| Chat hỗ trợ giữa khách và nhân viên | Khách có câu hỏi trước khi mua phải tìm cách liên hệ ngoài ứng dụng | xong `feature/support-chat`; chưa có thông báo đẩy, nên chỉ thấy tin mới khi đang mở màn hình |

## Tài liệu

| Mục | Vì sao | Trạng thái |
|---|---|---|
| README, hướng dẫn cài đặt, xử lý sự cố, CHANGELOG | Người mới không tự chạy được | xong `docs/readme-setup-changelog` |
| Ảnh chụp màn hình cho README | Người xem repo muốn thấy ứng dụng | chưa làm: chụp trên máy thật hoặc máy ảo với backend đã seed, đặt vào `docs/images` |

## Vận hành

| Mục | Vì sao | Trạng thái |
|---|---|---|
| CI chạy build, lint, test | Lỗi phải lộ ra trước khi gộp | xong (`ci/build-lint-test`) |
| Lớp ghi log và bộ bắt lỗi cuối | Lỗi ở máy khách hiện không để lại dấu vết | xong `feat/diagnostics` |
| Ký và phát hành bản release | Chưa có khóa ký | chưa làm: chủ dự án phải tạo và giữ keystore |
| Mã ứng dụng riêng thay cho `com.example.goodphone` | Google Play không nhận mã bắt đầu bằng `com.example` | chưa làm: chủ dự án chọn mã, rồi đổi `applicationId` trong `app/build.gradle` |
| Giấy phép mã nguồn (`LICENSE`) | Repo công khai mà không có giấy phép thì người khác không được dùng lại | chưa làm: chủ dự án chọn giấy phép |
| Tự báo thư viện cũ (Dependabot) | Bản vá bảo mật dễ bị bỏ sót | chưa làm: nó tự mở pull request trong repo, nên để chủ dự án bật |
| Địa chỉ máy chủ thật cho bản `prod` | Bản `prod` không dựng được khi thiếu địa chỉ https | chưa làm: cần chủ dự án đưa backend lên máy chủ thật |
