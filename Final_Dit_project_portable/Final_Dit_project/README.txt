# HOUSEHOLD WATER MONITORING AND RATIONING SYSTEM

## PROJECT OVERVIEW

The Household Water Monitor is a web-based prototype designed to help households record water levels in storage tanks, estimate available water, monitor changes in stored water and plan daily water use.

## TECHNOLOGIES USED

- HTML – Website structure
- CSS – Website design and presentation
- JavaScript – Calculations and application functionality
- Browser localStorage – Local data storage
- GitHub Pages – Website hosting

## MAIN FEATURES

1. Register vertical cylindrical and rectangular water tanks.
2. Calculate estimated tank capacity using internal dimensions.
3. Record water-level readings in centimetres.
4. Estimate the amount of water available in litres.
5. Display current water levels and low-water warnings.
6. Identify possible water supply arrivals and consumption by comparing readings.
7. Calculate recommended daily water allocation.
8. View water-reading history.
9. Export water-reading records as a CSV file.

## HOW TO USE THE SYSTEM

1. Open the website using a modern web browser.
2. Select My Tanks to register a water tank.
3. Select the tank shape and enter its internal dimensions.
4. Set the low-water warning level.
5. Enter the expected number of days until the next water supply.
6. Select Record Reading.
7. Choose the registered tank and enter the measured water height.
8. Save the reading.
9. Return to Overview to view the estimated water volume and water status.
10. Select History to review previous readings or export records.

## PROJECT FILES

index.html

Contains the website structure, styling and JavaScript functionality.

**README.txt

Contains project information, usage instructions and technical documentation.

## IMPORTANT TECHNICAL NOTES

**Manual Water-Level Readings**

Water levels are entered manually by the user. The current prototype does not connect to a physical water-level sensor or automatically collect IoT readings.

**Local Data Storage**

The application stores information in the browser's localStorage. Data is saved on the device and browser being used. It is not automatically shared between different devices or users.

Clearing browser data may remove saved records. Users should export their reading history regularly for backup.

**Tank Capacity and Water Volume**

The system estimates tank capacity and water volume using the dimensions entered by the user. Accuracy depends on correct measurements and the regular shape of the tank.

**Water Supply and Consumption Monitoring**

The system compares new readings with previous readings. A significant increase indicates a possible water supply arrival, while a significant decrease indicates possible water consumption.

These are estimates and do not independently confirm the actual cause of the change.

**Daily Water Allocation**

The system uses the following formula:

Daily Allocation = Remaining Water Volume ÷ Expected Days Until Next Supply

This provides a simple estimate to help households plan their water use.

## FUTURE IMPROVEMENTS

- Integration with physical water-level sensors.
- Automatic collection and transmission of water-level readings.
- Online database for storing information across multiple devices.
- User registration and household accounts.
- SMS and email notifications for low-water levels.
- Water consumption charts and detailed reports.
- Improved rationing recommendations based on household size and water requirements.

## PROJECT STATUS

This is an initial web-based prototype developed for academic demonstration and testing. The system can be expanded with IoT sensors, online database integration and additional monitoring features in future development.
