package app;

import java.util.InputMismatchException;
import java.util.Scanner;
import model.Product;
import model.Product.Category;
import model.StockItem;
import java.util.ArrayList; // Para armazenar múltiplos produtos/itens de estoque
import java.util.List;     // Mesmo que o de cima

public class App {

    private static Scanner scanner = new Scanner(System.in);
    private static List<Product> products = new ArrayList<>(); // Lista para armazenar produtos cadastrados
    private static List<StockItem> stockItems = new ArrayList<>(); // Lista para armazenar itens de estoque

    public static void main(String[] args) {
        System.out.println("--- Bem-vindo ao Sistema de Gestão Gato&Glacé ---");

        int option;
        do {
            displayMainMenu();
            option = getUserMenuOption();

            switch (option) {
                case 1:
                    registerProductAndStockItem();
                    break;
                case 2:
                    manageStock(); // Nova função para gerenciar estoque de itens existentes
                    break;
                case 3:
                    listAllProducts();
                    break;
                case 4:
                    listAllStockItems();
                    break;
                case 0:
                    System.out.println("Obrigado por usar o sistema Gato&Glacé. Até mais");
                    break;
                default:
                    System.out.println("Opção inválida. Por favor, escolha uma opção do menu.");
            }
            System.out.println("\nPressione Enter para continuar...");
            scanner.nextLine(); // Consumir a nova linha pendente após a leitura do int
            scanner.nextLine(); // Esperar pelo Enter
        } while (option != 0);

        scanner.close();
    }

    private static void displayMainMenu() {
        System.out.println("\n=== Menu Principal ===");
        System.out.println("1 - Cadastrar Novo Produto e Item de Estoque");
        System.out.println("2 - Gerenciar Estoque de Produto Existente (Adicionar/Remover)");
        System.out.println("3 - Listar Todos os Produtos");
        System.out.println("4 - Listar Todos os Itens de Estoque");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static int getUserMenuOption() {
        while (true) {
            try {
                int option = scanner.nextInt();
                return option;
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor, digite um número.");
                scanner.next(); // Consumir a entrada inválida
                System.out.print("Escolha uma opção: ");
            }
        }
    }

    private static void registerProductAndStockItem() {
        System.out.println("\n--- Cadastro de Novo Produto e Item de Estoque ---");

        String productName;
        Category productCategory = null;
        double productPrice = 0;
        int initialQuantity = 0;

        // 1. Nome do produto
        do {
            System.out.print("Digite o nome do produto: ");
            productName = scanner.nextLine().trim(); // Consumir a nova linha pendente
            productName = scanner.nextLine().trim(); // Ler a entrada real

            if (!productName.matches(".*[a-zA-Z].*")) {
                System.out.println(" Nome inválido. Deve conter letras.");
                productName = ""; // força repetição
            }
        } while (productName.isEmpty());

        // 2. Categoria do produto (já com validação)
        while (productCategory == null) {
            System.out.print("Digite a categoria do produto (1 para Doce, 2 para Cafe): ");
            String input = scanner.nextLine().trim();

            if (input.matches("\\d+")) {
                int categoryInput = Integer.parseInt(input);
                if (categoryInput == 1) {
                    productCategory = Category.DOCE;
                } else if (categoryInput == 2) {
                    productCategory = Category.CAFE;
                } else {
                    System.out.println("Categoria inválida. Use 1 para Doce ou 2 para Cafe.");
                }
            } else {
                System.out.println("Entrada inválida. Digite apenas números (1 ou 2).");
            }
        }

        // 3. Preço do produto (já com validação)
        boolean validPrice = false;
        while (!validPrice) {
            System.out.print("Digite o preço do produto: ");
            String input = scanner.nextLine().trim();

            try {
                productPrice = Double.parseDouble(input);
                if (productPrice < 0) {
                    System.out.println("Preço inválido. O valor deve ser positivo.");
                } else {
                    validPrice = true;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número válido para o preço.");
            }
        }

        Product newProduct = new Product(productName, productCategory, productPrice);
        products.add(newProduct); // Adiciona o produto à lista de produtos
        System.out.println("\n Produto cadastrado: " + newProduct);

        // 4. Quantidade inicial (já com validação)
        boolean validQuantity = false;
        while (!validQuantity) {
            System.out.print("Digite a quantidade inicial em estoque para este produto: ");
            String input = scanner.nextLine().trim();

            try {
                initialQuantity = Integer.parseInt(input);
                if (initialQuantity < 0) {
                    System.out.println(" Quantidade inválida. Deve ser zero ou maior.");
                } else {
                    validQuantity = true;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }

        StockItem newStockItem = new StockItem(newProduct, initialQuantity);
        stockItems.add(newStockItem); // Adiciona o item de estoque à lista
        System.out.println("Item de estoque cadastrado: " + newStockItem);
    }

    private static void manageStock() {
        if (stockItems.isEmpty()) {
            System.out.println("Nenhum item de estoque cadastrado para gerenciar.");
            return;
        }

        System.out.println("\n--- Gerenciar Estoque ---");
        listAllStockItems(); // Mostra os itens de estoque disponíveis

        System.out.print("Digite o ID do produto cujo estoque você deseja gerenciar: ");
        long productIdToManage = -1;
        try {
            productIdToManage = scanner.nextLong();
        } catch (InputMismatchException e) {
            System.out.println("Entrada inválida. Digite um número inteiro para o ID.");
            scanner.next(); // Consumir a entrada inválida
            return;
        }
        scanner.nextLine(); // Consumir a nova linha

        StockItem itemToManage = null;
        for (StockItem item : stockItems) {
            if (item.getProduct().getId() == productIdToManage) {
                itemToManage = item;
                break;
            }
        }

        if (itemToManage == null) {
            System.out.println("❌ Produto com ID " + productIdToManage + " não encontrado no estoque.");
            return;
        }

        System.out.println("\nEstoque atual para " + itemToManage.getProduct().getName() + ": " + itemToManage.getQuantity());
        System.out.println("1 - Adicionar Quantidade");
        System.out.println("2 - Remover Quantidade");
        System.out.print("Escolha uma opção: ");

        int stockOption = -1;
        try {
            stockOption = scanner.nextInt();
        } catch (InputMismatchException e) {
            System.out.println("Entrada inválida. Digite um número.");
            scanner.next(); // Consumir a entrada inválida
            return;
        }
        scanner.nextLine(); // Consumir a nova linha

        int amount = 0;
        boolean validAmount = false;
        while (!validAmount) {
            System.out.print("Digite a quantidade: ");
            String input = scanner.nextLine().trim();
            try {
                amount = Integer.parseInt(input);
                if (amount < 0) {
                    System.out.println("Quantidade inválida. Deve ser zero ou maior.");
                } else {
                    validAmount = true;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um número inteiro.");
            }
        }

        if (stockOption == 1) {
            itemToManage.addQuantity(amount);
            System.out.println("Estoque atualizado: " + itemToManage);
        } else if (stockOption == 2) {
            try {
                itemToManage.removeQuantity(amount);
                System.out.println(" Estoque atualizado: " + itemToManage);
            } catch (IllegalArgumentException e) {
                System.out.println(" Erro ao remover: " + e.getMessage());
            }
        } else {
            System.out.println(" Opção de gerenciamento de estoque inválida.");
        }
    }

    private static void listAllProducts() {
        if (products.isEmpty()) {
            System.out.println("\nNenhum produto cadastrado ainda.");
            return;
        }
        System.out.println("\n=== Lista de Todos os Produtos ===");
        for (Product product : products) {
            System.out.println(product);
        }
    }

    private static void listAllStockItems() {
        if (stockItems.isEmpty()) {
            System.out.println("\nNenhum item de estoque cadastrado ainda.");
            return;
        }
        System.out.println("\n=== Lista de Todos os Itens de Estoque ===");
        for (StockItem item : stockItems) {
            System.out.println(item);
        }
    }
}
