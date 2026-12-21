<img width="880" height="861" alt="Screenshot 2026-12-21 225609" src="https://github.com/user-attachments/assets/ef39e5e2-cf5c-4503-a21b-91599fa2b3c2" />
<img width="841" height="647" alt="Screenshot 2026-12-21 225701" src="https://github.com/user-attachments/assets/c1ee7b6f-2990-44be-ab64-f1e856801bd7" />
<img width="1240" height="815" alt="Screenshot 2026-12-21 225634" src="https://github.com/user-attachments/assets/68656922-0883-4b04-8610-f0a3f45baf53" />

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

```terminall
Use this two command first 

###################################################################################################
#                   javac -d out src\Main.java                                                    #
#                                                                                                 # 
#               java -cp out src.Main                                                             #
###################################################################################################
```
The application loads `data\inventory.csv` relative to the current directory.
Choose menu option `0` to save and exit. This overwrites that CSV with the
current inventory, so make a backup first if you need to preserve the original
sample data.
To run the Python inventory summary from the project root:   run below command
```
###################################################################################################
#                python python_support\analyze_inventory.py                                       #
###################################################################################################

