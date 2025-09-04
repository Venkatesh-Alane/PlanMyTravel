# JSON Data Loading Guide

Your "Where is My Train" application now supports loading JSON data into both H2 (development) and PostgreSQL (production) databases.

## 🗃️ **Data Structure**

### **Stations Data Format** (`stations.json`)
```json
[
  {
    "code": "GNT",
    "name": "Guntur Junction", 
    "state": "Andhra Pradesh",
    "zone": "SCR",
    "lat": 16.3067,
    "lng": 80.4365
  }
]
```

### **Train Data Format** (`trains.json` or similar)
```json
[
  {
    "trainNumber": "12759",
    "trainName": "Charminar Express",
    "trainType": "Express",
    "route": [
      {
        "stationCode": "GNT",
        "arrivalTime": "10:00",
        "departureTime": "10:05", 
        "haltTime": 5,
        "distance": "0",
        "day": 1,
        "fareSleeper": "100",
        "fareAc3": "300",
        "fareAc2": "500",
        "fareAc1": "800"
      }
    ]
  }
]
```

## 🚀 **How to Load Your Data**

### **Method 1: Automatic Loading (Recommended)**
1. Place your JSON files in `src/main/resources/data/`
2. Name them: `stations.json`, `trains.json`, etc.
3. Start the application: `mvn spring-boot:run`
4. Data loads automatically on startup if database is empty

### **Method 2: Manual Loading via API**
Once application is running, use these endpoints:

#### Load Stations Data
```bash
curl -X POST http://localhost:8080/api/trains/admin/load-stations
```

#### Load Train Data
```bash
# Load specific file
curl -X POST "http://localhost:8080/api/trains/admin/load-trains?fileName=trains.json"

# Load all available data files
curl -X POST http://localhost:8080/api/trains/admin/load-all-data
```

#### Check Data Summary
```bash
curl http://localhost:8080/api/trains/admin/data-summary
```

## 🛠️ **Database Setup Options**

### **Option 1: H2 Database (Default - Easiest)**
- No setup required
- In-memory database
- Perfect for development and testing
- Access H2 console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:trainrouting`
  - User: `sa`
  - Password: `password`

### **Option 2: PostgreSQL (Production)**
1. Install PostgreSQL
2. Create database:
   ```sql
   CREATE DATABASE trainrouting;
   CREATE USER trainuser WITH PASSWORD 'trainpass';
   GRANT ALL PRIVILEGES ON DATABASE trainrouting TO trainuser;
   ```
3. Run with PostgreSQL profile:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

## 📁 **File Locations**
Place your JSON files in:
```
src/main/resources/data/
├── stations.json          (Your station data)
├── trains.json           (Your train data) 
├── routes.json           (Alternative name)
├── train_routes.json     (Alternative name)
└── sample-trains.json    (Example provided)
```

## 🔍 **Supported Field Names**
The loader is flexible and supports multiple field name variations:

**Stations:**
- `code` or `stationCode` 
- `name` or `stationName`
- `lat` or `latitude`
- `lng` or `longitude`

**Trains:**
- `trainNumber` or `number` or `train_number`
- `trainName` or `name` or `train_name`
- `route` or `stops` or `stations`

**Route Stops:**
- `stationCode` or `code` or `station_code`
- `arrivalTime` or `arrival`
- `departureTime` or `departure`
- `haltTime` or `halt`
- `fareSleeper` or `fare_sleeper`

## 🧪 **Testing the Setup**

1. **Start Application:**
   ```bash
   mvn spring-boot:run
   ```

2. **Check Health:**
   ```bash
   curl http://localhost:8080/api/trains/health
   ```

3. **View Loaded Data:**
   ```bash
   curl http://localhost:8080/api/trains/stations
   curl http://localhost:8080/api/trains/trains
   ```

4. **Test Route Search:**
   ```bash
   curl -X POST http://localhost:8080/api/trains/search-routes \
     -H "Content-Type: application/json" \
     -d '{
       "sourceStationCode": "GNT",
       "destinationStationCode": "SBC",
       "maxConnections": 2,
       "maxCost": 1500.00,
       "preferredClass": "SLEEPER"
     }'
   ```

## 📝 **Next Steps**

1. **Add Your Station Data:** Replace/update `stations.json` with your complete station data
2. **Add Your Train Data:** Create `trains.json` with your train route information
3. **Configure Database:** Choose H2 for development or PostgreSQL for production
4. **Load Data:** Use automatic loading or manual API endpoints
5. **Test Routes:** Use the search API to find train connections

The system will automatically handle:
- ✅ Data validation and error handling
- ✅ Duplicate prevention 
- ✅ Flexible JSON format support
- ✅ Database schema creation
- ✅ Foreign key relationships
- ✅ Multi-hop route calculations

Your JSON data will be transformed into a fully functional train routing system with advanced connection finding capabilities!
