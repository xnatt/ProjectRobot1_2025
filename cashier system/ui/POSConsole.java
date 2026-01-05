package ui;

import model.Inventory;
import model.Product;
import model.Transaction; // 导入外部类
import service.ReturnService;
import service.SaleService;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class POSConsole {
    private Scanner scanner = new Scanner(System.in);
    private Inventory inventory = Inventory.getInstance();

    public void start() {
        System.out.println("===================== 超市POS系统 =====================");
        while (true) {
            System.out.println("\n请选择操作：");
            System.out.println("1. 收银");
            System.out.println("2. 退货");
            System.out.println("3. 退出系统");
            System.out.print("输入选项（1/2/3）：");
            int choice = scanner.nextInt();
            scanner.nextLine();

            try {
                switch (choice) {
                    case 1:
                        handleSale();
                        break;
                    case 2:
                        handleReturn();
                        break;
                    case 3:
                        System.out.println("感谢使用，系统退出！");
                        return;
                    default:
                        System.out.println("输入错误，请重新选择！");
                }
            } catch (Exception e) {
                System.out.println("操作失败：" + e.getMessage());
            }
        }
    }

    private void handleSale() throws Exception {
        System.out.println("\n===== 收银操作 =====");
        // 列表声明修正
        List<Transaction.TransactionItem> saleItems = new ArrayList<>();

        while (true) {
            System.out.print("输入商品ID（输入0结束添加）：");
            String productId = scanner.nextLine();
            if ("0".equals(productId)) break;

            Product product = inventory.getProductById(productId);
            if (product == null) {
                System.out.println("商品不存在，请重新输入！");
                continue;
            }

            System.out.printf("商品名称：%s，单价：%.2f元，当前库存：%d件%n",
                    product.getName(), product.getPrice(), product.getStockQuantity());
            System.out.print("输入购买数量：");
            int quantity = scanner.nextInt();
            scanner.nextLine();

            // 添加元素修正
            saleItems.add(new Transaction.TransactionItem(
                    product.getProductId(),
                    product.getName(),
                    quantity,
                    product.getPrice()
            ));
            System.out.println("商品添加成功！");
        }

        if (saleItems.isEmpty()) {
            System.out.println("未添加任何商品，收银操作取消！");
            return;
        }

        SaleService saleService = new SaleService(saleItems);
        saleService.execute();
    }

    private void handleReturn() throws Exception {
        System.out.println("\n===== 退货操作 =====");
        // 列表声明修正
        List<Transaction.TransactionItem> returnItems = new ArrayList<>();

        while (true) {
            System.out.print("输入退货商品ID（输入0结束添加）：");
            String productId = scanner.nextLine();
            if ("0".equals(productId)) break;

            Product product = inventory.getProductById(productId);
            if (product == null) {
                System.out.println("商品不存在，无法退货！");
                continue;
            }

            System.out.printf("商品名称：%s，单价：%.2f元%n",
                    product.getName(), product.getPrice());
            System.out.print("输入退货数量：");
            int quantity = scanner.nextInt();
            scanner.nextLine();

            // 添加元素修正
            returnItems.add(new Transaction.TransactionItem(
                    product.getProductId(),
                    product.getName(),
                    quantity,
                    product.getPrice()
            ));
            System.out.println("退货商品添加成功！");
        }

        if (returnItems.isEmpty()) {
            System.out.println("未添加任何退货商品，退货操作取消！");
            return;
        }

        ReturnService returnService = new ReturnService(returnItems);
        returnService.execute();
    }
}