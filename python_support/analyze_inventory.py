import csv
from collections import defaultdict
from pathlib import Path

FILE_PATH = Path("data/inventory.csv")


def load_inventory():
    if not FILE_PATH.exists():
        print("Inventory file not found.")
        print("Run the Java application and add products first.")
        return []

    with open(FILE_PATH, "r", newline="", encoding="utf-8") as file:
        return list(csv.DictReader(file))


def analyze_inventory():
    products = load_inventory()

    if not products:
        return

    total_units = 0
    total_value = 0.0
    category_count = defaultdict(int)
    low_stock = []

    for product in products:
        quantity = int(product["quantity"])
        price = float(product["price"])
        reorder_level = int(product["reorderLevel"])

        total_units += quantity
        total_value += quantity * price
        category_count[product["category"]] += 1

        if quantity <= reorder_level:
            low_stock.append(product)

    print("\n===== PYTHON INVENTORY ANALYSIS =====")
    print("Total product types:", len(products))
    print("Total stock units:", total_units)
    print(f"Total inventory value: Rs. {total_value:.2f}")

    print("\nProducts by category:")
    for category, count in category_count.items():
        print(f"{category}: {count} products")

    print("\nLow-stock products:")
    if low_stock:
        for product in low_stock:
            print(
                product["id"],
                "|", product["name"],
                "| Quantity:", product["quantity"],
                "| Reorder level:", product["reorderLevel"]
            )
    else:
        print("No low-stock products.")

    print("\n===== ANALYSIS COMPLETE =====")


if __name__ == "__main__":
    analyze_inventory()