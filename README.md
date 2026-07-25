# demoreport — Spring Boot + JasperReports PDF API

API สำหรับ generate เอกสาร PDF ด้วย JasperReports
โครงพื้นฐานพร้อมใช้งาน + endpoint ตัวอย่าง 1 เส้น (`sales-summary`)

- Java 21, Spring Boot 3.5.x
- JasperReports 6.21.5 (compile `.jrxml` ตอน runtime + cache ไว้ในหน่วยความจำ)
- ฟอนต์ **Sarabun** (SIL OFL) ฝังมาในโปรเจกต์แล้ว → ภาษาไทยไม่กลายเป็นสี่เหลี่ยม

---

## Quick start

```bash
./mvnw spring-boot:run
```

เรียก API:

```bash
curl -X POST "http://localhost:8080/api/v1/reports/sales-summary/pdf" \
  -H "Content-Type: application/json" \
  -d @sample-request.json \
  -o sales-summary.pdf
```

เปิดดูใน browser แทนการดาวน์โหลด ให้ต่อ `?inline=true`

---

## API

### `POST /api/v1/reports/sales-summary/pdf`

| | |
|---|---|
| Request | `application/json` |
| Response | `application/pdf` (`Content-Disposition: attachment`) |
| Query param | `inline` (default `false`) — `true` = แสดงใน browser |

**Request body**

```json
{
  "reportTitle": "รายงานสรุปยอดขาย / Sales Summary Report",
  "documentNo": "INV-2026-0001",
  "customerName": "บริษัท เดโม รีพอร์ต จำกัด (มหาชน)",
  "issuedDate": "2026-07-25",
  "items": [
    { "description": "ค่าพัฒนาระบบรายงาน", "quantity": 2, "unitPrice": 15000.00 },
    { "description": "Annual maintenance (MA) ปีที่ 1", "quantity": 1, "unitPrice": 8500.50 }
  ]
}
```

| Field | Required | หมายเหตุ |
|---|---|---|
| `reportTitle` | ไม่ | ว่างไว้จะใช้ค่า default |
| `documentNo` | ใช่ | ใช้เป็นชื่อไฟล์ PDF ด้วย |
| `customerName` | ใช่ | |
| `issuedDate` | ไม่ | `yyyy-MM-dd`, ว่างไว้ = วันที่ปัจจุบัน |
| `items[]` | ใช่ | อย่างน้อย 1 รายการ |
| `items[].quantity` | ใช่ | จำนวนเต็ม ≥ 1 |
| `items[].unitPrice` | ใช่ | ≥ 0, ทศนิยม 2 ตำแหน่ง |

ยอดรวมของแต่ละบรรทัดและยอดรวมทั้งสิ้นคำนวณฝั่ง server (client ไม่ต้องส่งมา)

**ตัวอย่าง error (400)** — RFC 9457 problem detail

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "Request payload is invalid",
  "errors": { "items[0].quantity": "must be greater than or equal to 1" }
}
```

---

## โครงสร้างโปรเจกต์

```
src/main/java/com/example/demoreport/
├── config/ReportProperties.java        # config ของ template (path, cache)
├── controller/ReportController.java    # REST endpoint
├── dto/                                # request payload + validation
├── exception/                          # problem-detail error handling
└── service/
    ├── JasperReportService.java        # ตัวกลางคุย JasperReports (ใช้ซ้ำได้ทุกรายงาน)
    ├── SalesReportService.java         # business logic ของรายงานนี้
    └── SalesReportRow.java             # bean ที่ส่งเข้า datasource

src/main/resources/
├── reports/sales_summary.jrxml         # template
├── fonts/                              # Sarabun + fonts.xml (font extension)
├── jasperreports_extension.properties  # ลงทะเบียนฟอนต์กับ Jasper
└── application.yml
```

---

## วิธีเพิ่มรายงานใหม่

1. วางไฟล์ `.jrxml` ไว้ที่ `src/main/resources/reports/<ชื่อรายงาน>.jrxml`
2. สร้าง service ที่แปลง request → `Map<String, Object>` (parameters) + `List<bean>` (detail rows)
3. เรียก `jasperReportService.exportToPdf("<ชื่อรายงาน>", parameters, rows)`
4. เพิ่ม endpoint ใน controller

หมายเหตุ:
- bean ที่ใช้เป็น detail row **ต้องมี getter** (`getAmount()`) เพราะ `JRBeanCollectionDataSource`
  อ่านค่าผ่าน JavaBean property — Java `record` จะใช้ไม่ได้
- ถ้ามีไฟล์ `.jasper` (compile ไว้ล่วงหน้า) วางคู่กัน ระบบจะเลือกใช้ไฟล์นั้นก่อน `.jrxml`

### ตอนแก้ template

ตั้งค่า `app.report.cache-templates: false` ใน `application.yml` เพื่อให้แก้ `.jrxml`
แล้วเห็นผลทันทีโดยไม่ต้อง restart

---

## ฟอนต์ภาษาไทย

Sarabun ถูกลงทะเบียนเป็น JasperReports font extension (`fonts/fonts.xml`) โดยตั้ง
`pdfEmbedded=true` + `Identity-H` ทำให้ตัวอักษรไทยฝังลงใน PDF จริง ๆ

ใน `.jrxml` เรียกใช้ผ่าน `fontName="Sarabun"` (ไฟล์นี้ตั้ง default style ไว้ให้แล้ว)

เปลี่ยนไปใช้ฟอนต์อื่น (เช่น TH Sarabun New): วางไฟล์ `.ttf` ใน `src/main/resources/fonts/`
แล้วแก้ `fonts.xml` ให้ชี้ไปยังไฟล์ใหม่

---

## Build & test

```bash
./mvnw test        # unit + integration test (ตรวจว่าได้ไฟล์ PDF จริง)
./mvnw package     # ได้ target/demoreport-0.0.1-SNAPSHOT.jar
java -jar target/demoreport-0.0.1-SNAPSHOT.jar
```

---

## License

โค้ดในโปรเจกต์นี้เป็นตัวอย่างสำหรับใช้งานต่อได้อิสระ
ฟอนต์ Sarabun อยู่ภายใต้ SIL Open Font License 1.1 — ดู `src/main/resources/fonts/OFL.txt`
