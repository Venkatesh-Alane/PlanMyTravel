# Where Is My Train - Multi-Connection Train Routing Application

A sophisticated Spring Boot application that finds train routes between stations with advanced features including multi-hop connections, cost-based filtering, and intelligent routing that considers stations not directly between source and destination.

## Key Features

### 🚆 Advanced Route Finding
- **Direct Trains**: Find trains that directly connect source to destination
- **Multi-Connection Routes**: Support for connecting trains with configurable connection limits
- **Intelligent Routing**: Includes routes through intermediate stations (e.g., Guntur → Vijayawada → Bangalore)
- **Cost-Based Filtering**: Filter routes based on maximum cost preferences

### 🎯 Smart Connection Logic
- Minimum connection time validation (30 minutes buffer)
- Multiple travel class support (Sleeper, AC3, AC2, AC1)
- Cost optimization across multiple segments
- Flexible hop count configuration

### 📊 Comprehensive Data Model
- **Stations**: Complete station information with codes, names, locations
- **Trains**: Train details with numbers, names, and types
- **Routes**: Detailed routing with timings, distances, and fare information

## Technology Stack

- **Backend**: Spring Boot 3.2.0, Java 17
- **Database**: PostgreSQL with JPA/Hibernate
- **Build Tool**: Maven
- **APIs**: RESTful web services

## API Endpoints

### Route Search
```http
POST /api/trains/search-routes
Content-Type: application/json

{
  "sourceStationCode": "GNT",
  "destinationStationCode": "SBC",
  "maxConnections": 2,
  "maxCost": 1500.00,
  "preferredClass": "SLEEPER"
}
```

### Station Operations
- `GET /api/trains/stations` - Get all stations
- `GET /api/trains/stations/search?query={term}` - Search stations
- `GET /api/trains/stations/{stationCode}` - Get station by code

### Train Operations
- `GET /api/trains/trains` - Get all trains
- `GET /api/trains/trains/search?query={term}` - Search trains
- `GET /api/trains/trains/{trainNumber}` - Get train by number

## Database Setup

### PostgreSQL Configuration
1. Install PostgreSQL
2. Create database and user:
```sql
CREATE DATABASE trainrouting;
CREATE USER trainuser WITH PASSWORD 'trainpass';
GRANT ALL PRIVILEGES ON DATABASE trainrouting TO trainuser;
```

### Application Properties
Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/trainrouting
spring.datasource.username=trainuser
spring.datasource.password=trainpass
```

## Data Loading

### Station Data Format
Place your station data in `src/main/resources/data/stations.json`:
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

### Train Data Format
For train route data, create files in `src/main/resources/data/` with format:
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

## Running the Application

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 12+

### Build and Run
```bash
# Clone and navigate to project
cd "Where is My Train"

# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Health Check
```bash
curl http://localhost:8080/api/trains/health
```

## Example Usage

### Search for Routes with Connections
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

### Response Format
```json
{
  "journeys": [
    {
      "segments": [
        {
          "trainNumber": "12759",
          "trainName": "Charminar Express",
          "sourceStationCode": "GNT",
          "sourceStationName": "Guntur Junction",
          "destinationStationCode": "BZA",
          "destinationStationName": "Vijayawada Junction",
          "departureTime": "10:05",
          "arrivalTime": "11:30",
          "fare": 150.00,
          "travelClass": "SLEEPER",
          "duration": "01:25"
        }
      ],
      "totalCost": 400.00,
      "numberOfConnections": 0,
      "journeyType": "DIRECT"
    }
  ],
  "searchSummary": "Found 1 routes from GNT to SBC",
  "totalRoutesFound": 1
}
```

## Key Algorithm Features

### Multi-Hop Connection Logic
- Recursively finds connections through intermediate stations
- Validates connection times and feasibility
- Optimizes for cost and travel time
- Supports complex routing scenarios

### Cost Optimization
- Calculates total journey cost across all segments
- Filters results based on user-defined budget
- Supports different travel classes with varying pricing

### Intelligent Station Selection
- Considers all possible intermediate stations
- Not limited to direct route stations
- Enables discovery of alternative routing options

## Development

### Adding New Data
1. Place JSON files in `src/main/resources/data/`
2. Use `DataLoaderService.loadTrainData()` method
3. Data is automatically loaded on application startup

### Extending Functionality
- Add new search criteria in `RouteSearchRequest`
- Implement additional routing algorithms in `TrainRoutingService`
- Create new endpoints in `TrainController`

## Troubleshooting

### Common Issues
1. **Database Connection**: Verify PostgreSQL is running and credentials are correct
2. **Data Loading**: Check JSON format and file placement in resources/data/
3. **API Errors**: Validate request format and station codes

### Logs
Check application logs for detailed error information:
```bash
mvn spring-boot:run | grep ERROR
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement changes with tests
4. Submit a pull request

## License

This project is licensed under the MIT License.
