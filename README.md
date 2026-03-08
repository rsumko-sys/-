# Coordinate Converter

REST-сервіс для конвертації координат між:

- WGS84 (географічні)
- СК-42 (Gauss-Kruger)
- УСК-2000 zone-based
- УСК-2000 CM-based

Використовує:

- GeoTools
- Spring Boot
- EPSG registry

---

# Підтримувані формати

### WGS84 Decimal

```
48.07068, 37.73036
48.07068 37.73036
N 48.07068 E 37.73036
```

### WGS84 DMS

```
48°04'14.448"N 37°43'49.296"E
```

### СК-42

```
5327170 7405496 7
```

де:

```
X Y ZONE
```

### УСК-2000 zone-based

```
5327170 7405496 6
```

### УСК-2000 CM-based

```
5327170 7405496 33
```

де:

```
CM = 21 / 27 / 33 / 39
```

---

# Запуск

```
mvn spring-boot:run
```

або

```
mvn clean package
java -jar target/coordinate-converter.jar
```

---

# REST API

## POST

```
/api/coordinates/convert
```

### Request

```json
{
  "input": "48.07068, 37.73036"
}
```

### Response

```json
{
  "detectedFormat": "WGS84_DD",
  "wgs84": {
    "latitude": 48.07068,
    "longitude": 37.73036
  },
  "sk42": {
    "x": 5327170.11,
    "y": 7405496.22,
    "zone": 7
  }
}
```

---

# Важливо

GeoTools використовує **axis order EPSG definition**, тому:

```
longitude, latitude
```

вхід для geographic CRS.

---

# NTv2 Grid

Для точної трансформації потрібно:

```
UA_and_Kiev_DZK_9m.gsb
```

Покласти сюди:

```
src/main/resources/org/geotools/referencing/factory/gridshift/
```

---

# Відомі ризики

1. Axis order у projected CRS треба перевіряти round-trip тестами.
2. Без NTv2 точність може бути гіршою.
3. MGRS/UTM поки не конвертуються у ядро.

---

# License

MIT
