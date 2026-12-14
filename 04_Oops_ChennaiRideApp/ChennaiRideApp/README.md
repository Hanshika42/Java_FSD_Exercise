# Chennai Ride App — Core Java 17

A dependency-free, in-memory Chennai ride-hailing simulation built for the OOP assignment. It uses Java 17 and the JDK only: no Spring, database, Maven, server, or third-party JARs.

## Requirements

- JDK 17 or newer (`java -version` and `javac -version`).
- Windows, macOS, or Linux.

## Run on Windows

1. Extract the ZIP completely.
2. Open the extracted `OopsConcept-main` folder in VS Code.
3. Open **Terminal → New Terminal** (PowerShell).
4. Run:

```powershell
.\build.bat
```

The script compiles every source file with `javac --release 17`, runs the console application, and then runs the automated self-checks. A successful run ends with `ALL 12 SCENARIOS PASSED.` and `SELF-CHECK RESULT: 39 passed, 0 failed`.

## Run on macOS / Linux

```bash
chmod +x build.sh
./build.sh
```

## Manual compile and run

From the project root:

```powershell
if (Test-Path out) { Remove-Item out -Recurse -Force }
New-Item -ItemType Directory -Path out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d out $sources
java -cp out com.ridehailing.app.Main
java -cp out com.ridehailing.check.SelfCheck
```

## Project structure

```text
src/com/ridehailing/
├── app/          Main application and 12-scenario runner
├── check/        Milestone checks and automated SelfCheck
├── exception/    Checked business exceptions
├── model/
│   ├── common/   Money, Location, ChennaiPlaces, ServiceArea
│   ├── discount/ Coupon model and discount types
│   ├── payment/  Payable, cash, UPI, wallet and payment statuses
│   ├── ride/     Ride, receipts, outstanding fees, timeline and statuses
│   ├── user/     User, Customer, Captain and captain status
│   └── vehicle/  Vehicle hierarchy and vehicle types
├── notification/ Notifier implementations and notification log
├── service/      Fare, matching, payment, cancellation, OTP, route, ratings and earnings
└── time/         SimulatedClock
```

## OOP concept map

| Concept | Example in this project |
|---|---|
| Encapsulation | Private state and controlled transition methods in `Ride`, `Customer`, and `Captain` |
| Abstraction | Abstract `User`, `Vehicle`, and `Cab` classes |
| Inheritance | `User` → `Customer` / `Captain`; `Vehicle` → `Bike` / `Auto` / `Cab` |
| Multilevel inheritance | `Vehicle` → `Cab` → `CabEconomy` / `CabPremium` |
| Runtime polymorphism | Vehicle subclasses supply fare rates; `PaymentService` accepts `Payable` |
| Interfaces | `Payable` and `Notifier` |
| Composition / association | Captain owns a vehicle reference; rides associate customer, captain and vehicle |
| Immutability / value objects | `Money`, `Location`, `FareReceipt`, `FareEstimate` |
| Enums | Ride, vehicle, captain, payment and cancellation states |
| Custom exceptions | Checked `RideHailingException` subclasses for business failures |

## Important implementation notes

- Rupee amounts use `Money`, backed by `BigDecimal` and two-decimal `HALF_UP` rounding.
- `RideOtpService` issues deterministic seeded OTPs and cancels after three incorrect attempts without a fee.
- `TripRouteService` applies one destination change or an early end and updates the ride's actual distance.
- `RideCancellationService` applies the two-minute free-cancellation window and a five-minute no-show wait rule. `OutstandingFeeService` carries fees to the next successful payment and retains the original captain as beneficiary.
- `UpiPayment` returns `PENDING` during a simulated outage; a new payment attempt can then use another method.
- `Main` and the scenario runner use deterministic timestamps. A few legacy compatibility/test paths still use the system clock; see `PROJECT_STATUS.md` for the remaining scope limitations.

## Checked vs unchecked exceptions

`RideHailingException` and its subclasses are checked exceptions so callers must handle business outcomes such as invalid OTPs or unavailable captains. Invalid constructor arguments and illegal state transitions use unchecked `IllegalArgumentException` or `IllegalStateException`.

## Output and checks

`output.txt` contains the captured output of the latest clean build. Run `SelfCheck` independently with:

```powershell
java -cp out com.ridehailing.check.SelfCheck
```

The 12 console scenarios are deterministic demonstration workflows and the 39 self-checks pass. Review `PROJECT_STATUS.md` for the remaining gaps before academic submission.
