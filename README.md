# Hướng dẫn chạy và kiểm tra ứng dụng Pharmacy Kafka (ss10)

Dự án này cấu hình tự động 3 Kafka Topics với số lượng Partitions khác nhau cho hiệu thuốc sử dụng Spring Boot và Gradle:
- `medicine-stock-events`: 3 partitions (nhập/xuất kho)
- `medicine-price-updates`: 1 partition (cập nhật giá)
- `pharmacy-notifications`: 2 partitions (thông báo)

---

## 1. Khởi chạy Kafka Broker (bằng Docker Compose)

Tại thư mục `ss10-md04-rikkei`, khởi chạy container Kafka chạy chế độ KRaft:
```bash
docker compose up -d
```
*Lưu ý: Lệnh này sẽ tạo một container có tên `kafka-pharmacy` chạy trên cổng `9092`.*

---

## 2. Khởi chạy ứng dụng Spring Boot để tự động tạo Topics

Sử dụng Gradle Wrapper để chạy ứng dụng. Khi ứng dụng khởi động thành công, nó sẽ kết nối đến Kafka và tạo các topic tự động:
```bash
./gradlew bootRun
```

---

## 3. Kiểm tra danh sách Topic & Partitions (như hình yêu cầu)

Sử dụng CLI của Kafka bên trong container để xác thực:

### Xem danh sách các Topics đang hoạt động:
```bash
docker exec -it kafka-pharmacy /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```
**Kết quả mong muốn:**
```text
medicine-price-updates
medicine-stock-events
pharmacy-notifications
```

### Xem cấu hình chi tiết (đặc biệt là số lượng Partitions):
```bash
docker exec -it kafka-pharmacy /opt/kafka/bin/kafka-topics.sh --describe --topic medicine-stock-events --bootstrap-server localhost:9092
```
**Kết quả mong muốn:**
```text
Topic: medicine-stock-events    TopicId: ... PartitionCount: 3    ReplicationFactor: 1    Configs:
    Topic: medicine-stock-events    Partition: 0    Leader: 1    Replicas: 1    Isr: 1
    Topic: medicine-stock-events    Partition: 1    Leader: 1    Replicas: 1    Isr: 1
    Topic: medicine-stock-events    Partition: 2    Leader: 1    Replicas: 1    Isr: 1

---

## 4. Kiểm tra Producer gửi sự kiện Đơn hàng thuốc (Bài tập 2)

Ứng dụng `pharmacy-service` đã được cấu hình Kafka Producer để gửi thông tin đơn hàng dưới dạng JSON với key là `medicineId`.

### API Bán thuốc / Thanh toán:
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/v1/orders/checkout`
* **Headers:** `Content-Type: application/json`
* **Body:**
  ```json
  {
    "orderId": "ord-9999",
    "medicineId": "med-panadol",
    "quantity": 5
  }
  ```

### Kiểm tra bằng cURL:
```bash
curl -X POST http://localhost:8080/api/v1/orders/checkout \
  -H "Content-Type: application/json" \
  -d '{"orderId": "ord-9999", "medicineId": "med-panadol", "quantity": 5}'
```

### Kết quả phản hồi (Response):
```json
{
  "status": "SUCCESS",
  "message": "Thanh toán thành công và đã gửi sự kiện lên Kafka",
  "data": {
    "orderId": "ord-9999",
    "medicineId": "med-panadol",
    "quantity": 5,
    "timestamp": 1720000000000
  }
}
```

### Cách xác thực sự kiện đã gửi lên Kafka:
Bạn có thể chạy công cụ CLI của Kafka để lắng nghe (consume) các sự kiện được gửi vào topic `medicine-stock-events` xem key và value:
```bash
docker exec -it kafka-pharmacy /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic medicine-stock-events \
  --from-beginning \
  --property print.key=true \
  --property key.separator=" -> "
```
**Kết quả in ra mong muốn:**
```text
med-panadol -> {"orderId":"ord-9999","medicineId":"med-panadol","quantity":5,"timestamp":1720000000000}
```
*(Key là `med-panadol` đảm bảo tất cả đơn hàng của thuốc Panadol luôn vào chung một Partition)*

---

## 5. Kiểm tra Consumer cập nhật kho dược tự động (Bài tập 3)

Dịch vụ `inventory-service` lắng nghe topic `medicine-stock-events` với group ID `inventory-group` và tự động trừ số lượng tồn kho trong cơ sở dữ liệu (H2 In-Memory) khi nhận được sự kiện.

### Dữ liệu ban đầu (Database Seeded):
* `med-001` (Paracetamol): Tồn kho ban đầu là **100**
* `med-002` (Panadol): Tồn kho ban đầu là **150**
* `med-003` (Aspirin): Tồn kho ban đầu là **200**

### Quy trình kiểm tra thực tế:

#### Bước 1: Kiểm tra số lượng tồn kho ban đầu của thuốc Panadol (`med-002`):
* **Request:**
  ```bash
  curl http://localhost:8081/warehouse/check?id=med-002
  ```
* **Response:**
  ```text
  Central Warehouse: Medicine Panadol is IN STOCK (Quantity: 150)
  ```

#### Bước 2: Thực hiện đặt mua 10 hộp Panadol qua `pharmacy-service`:
* **Request:**
  ```bash
  curl -X POST http://localhost:8080/api/v1/orders/checkout \
    -H "Content-Type: application/json" \
    -d '{"medicineId": "med-002", "quantity": 10}'
  ```
* **Response:**
  ```json
  {
    "status": "SUCCESS",
    "message": "Thanh toán thành công và đã gửi sự kiện lên Kafka",
    "data": {
      "orderId": "random-uuid-here",
      "medicineId": "med-002",
      "quantity": 10,
      "timestamp": 1720000000000
    }
  }
  ```

#### Bước 3: Kiểm tra Logs của `inventory-service` để xem Consumer hoạt động:
Khi nhận được sự kiện, `inventory-service` sẽ ghi nhận log:
```text
Received OrderEvent from Kafka: OrderEvent(orderId=random-uuid-here, medicineId=med-002, quantity=10, timestamp=1720000000000)
Successfully updated inventory. Reduced stock of medicineId med-002 by quantity 10
```

#### Bước 4: Kiểm tra lại số lượng tồn kho của thuốc Panadol (`med-002`):
* **Request:**
  ```bash
  curl http://localhost:8081/warehouse/check?id=med-002
  ```
* **Response (Đã tự động trừ tồn kho còn 140):**
  ```text
  Central Warehouse: Medicine Panadol is IN STOCK (Quantity: 140)
  ```

---

## 6. Kiểm tra Fan-out Pattern (Bài tập 4)

Khi một đơn hàng được tạo qua `pharmacy-service`, sự kiện sẽ được gửi lên Kafka topic `medicine-stock-events` và kích hoạt đồng thời cả hai dịch vụ tiêu thụ độc lập:
1. **`inventory-service`** (Nhóm: `inventory-group`) thực hiện trừ kho.
2. **`notification-service`** (Nhóm: `notification-group`) thực hiện gửi email hóa đơn.

### Quy trình kiểm tra thực tế:

#### Bước 1: Khởi động thêm dịch vụ `notification-service` trên cổng `8082`:
```bash
./gradlew :notification-service:bootRun
```

#### Bước 2: Thực hiện đặt mua hàng qua `pharmacy-service`:
```bash
curl -X POST http://localhost:8080/api/v1/orders/checkout \
  -H "Content-Type: application/json" \
  -d '{"orderId": "0443a2b7-c80f-4bf9-93e3-2a2f7de13659", "medicineId": "1", "quantity": 5}'
```

#### Bước 3: Quan sát console log ở 2 service độc lập để thấy cơ chế Fan-out hoạt động song song:

##### Tại console log của `inventory-service`:
```text
Received OrderEvent from Kafka: OrderEvent(orderId=0443a2b7-c80f-4bf9-93e3-2a2f7de13659, medicineId=1, quantity=5, timestamp=...)
Successfully updated inventory. Reduced stock of medicineId 1 by quantity 5
```

##### Tại console log của `notification-service` (khớp hoàn toàn với hình ảnh kết quả mong muốn):
```text
Đã gửi đơn hàng: 0443a2b7-c80f-4bf9-93e3-2a2f7de13659 với Key: 1
Hibernate: 
    select
        m1_0.id,
        m1_0.description,
        m1_0.medicine_name,
        m1_0.price,
        m1_0.quantity 
    from
        medicinse m1_0 
    where
        m1_0.id=?
Đã gửi thông báo tới email khách hàng
Hóa đơn cho đơn hàng 0443a2b7-c80f-4bf9-93e3-2a2f7de13659 đã được gửi tới khách hàng
```



```
