# Smart Warehouse Management System

A console-based warehouse inventory program written in Java, with a Python
utility for summarizing inventory from the shared CSV file.

## What the project does

The Java application loads products from `data/inventory.csv` and provides
menu actions to:

- Add, view, update, and delete products.
- Receive and issue stock, search products, and sort inventory.
- Show low-stock and expiry alerts and calculate inventory totals.
- Queue and dispatch customer orders, undo the latest inventory operation,
  and display the warehouse rack map.
- Demonstrate crate shifting with Tower of Hanoi.
- Save inventory changes back to `data/inventory.csv` when exiting.

The Python analyzer reads the same inventory file and reports product counts,
stock units, total inventory value, category counts, and low-stock products.
The sample inventory contains 10 products with numeric IDs `1` through `10`.
`data/transactions.csv` contains 10 sample opening-stock records with
transaction IDs `1` through `10` and matching product IDs. It is included as
sample data; the current Java application does not read or update it.

## Prerequisites

- Java Development Kit (JDK) 17 or newer.
- Python 3.8 or newer for the optional inventory analyzer.

No third-party packages are required.

## Setup and run (Windows PowerShell)

Open PowerShell in the project root (the folder containing `src`, `data`, and
`python_support`). Compile and start the Java application:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
###################################################################################################
#                   javac -d out src\Main.java                                                    #
#                                                                                                 # 
#               java -cp out src.Main                                                         #
###################################################################################################
```
The application loads `data\inventory.csv` relative to the current directory.
Choose menu option `0` to save and exit. This overwrites that CSV with the
current inventory, so make a backup first if you need to preserve the original
sample data.
###################################################################################################
#         To run the Python inventory summary from the project root:                              #
#                                                                                                 #
#                                                                                                 # ###################################################################################################
#                python python_support\analyze_inventory.py                                       #
###################################################################################################

## Testing

There is no configured automated test framework in the project. The project
was validated by compiling Java, exercising the console workflow against
temporary inventory data, and running the Python analyzer on both the sample
CSV and Java-saved CSV. See the [test case report](docs/testcase) for scenarios
and results.
