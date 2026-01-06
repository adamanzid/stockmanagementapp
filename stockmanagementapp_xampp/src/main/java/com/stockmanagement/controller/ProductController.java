package com.stockmanagement.controller;

import com.stockmanagement.exception.DAOException;
import com.stockmanagement.exception.DataNotFoundException;
import com.stockmanagement.exception.DuplicateDataException;
import com.stockmanagement.model.Product;
import com.stockmanagement.service.ProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class ProductController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField referenceField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private TextField quantityField;
    @FXML
    private TextField priceField;
    @FXML
    private TextField locationField;
    @FXML
    private CheckBox activeCheckBox;
    @FXML
    private TextField searchField;

    @FXML
    private TableView<Product> productTable;
    @FXML
    private TableColumn<Product, Integer> idColumn;
    @FXML
    private TableColumn<Product, String> nameColumn;
    @FXML
    private TableColumn<Product, String> referenceColumn;
    @FXML
    private TableColumn<Product, Integer> quantityColumn;
    @FXML
    private TableColumn<Product, Double> priceColumn;
    @FXML
    private TableColumn<Product, String> locationColumn;
    @FXML
    private TableColumn<Product, String> statusColumn;

    @FXML
    private Button saveButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button clearButton;
    @FXML
    private Label statusLabel;
    @FXML
    private Label totalProductsLabel;

    private final ProductService productService;
    private final ObservableList<Product> productList;
    private Product selectedProduct;

    public ProductController() {
        this.productService = new ProductService();
        this.productList = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        try {
            loadProducts();
        } catch (Exception e) {
            showStatus("Database connection failed. Please check your settings.", true);
        }
        setupTableSelectionListener();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        activeCheckBox.setSelected(true);
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        referenceColumn.setCellValueFactory(new PropertyValueFactory<>("reference"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        statusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatusText()));

        productTable.setItems(productList);
    }

    private void setupTableSelectionListener() {
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        selectedProduct = newSelection;
                        populateFields(newSelection);
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);
                        saveButton.setDisable(true);
                    } else {
                        // Clear selection logic if needed, but usually handled by clearFields
                    }
                }
        );
    }

    private void loadProducts() {
        try {
            productList.clear();
            productList.addAll(productService.getAllProducts());
            updateTotalProductsLabel();
            showStatus("Loaded " + productList.size() + " products", false);
        } catch (DAOException e) {
            showStatus("Error loading products: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleSave() {
        try {
            Product product = createProductFromFields();
            productService.createProduct(product);
            loadProducts();
            clearFields();
            showStatus("✓ Product created successfully", false);
        } catch (DuplicateDataException | IllegalArgumentException e) {
            showStatus("✗ Validation Error: " + e.getMessage(), true);
        } catch (DAOException e) {
            showStatus("✗ Database Error: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedProduct == null) return;

        try {
            Product product = createProductFromFields();
            product.setId(selectedProduct.getId());
            productService.updateProduct(product);
            loadProducts();
            clearFields();
            showStatus("✓ Product updated successfully", false);
        } catch (DuplicateDataException | IllegalArgumentException e) {
            showStatus("✗ Validation Error: " + e.getMessage(), true);
        } catch (DataNotFoundException e) {
            showStatus("✗ Error: " + e.getMessage(), true);
        } catch (DAOException e) {
            showStatus("✗ Database Error: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedProduct == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Product");
        alert.setContentText("Are you sure you want to delete product: " +
                selectedProduct.getName() + " (" + selectedProduct.getReference() + ")?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                productService.deleteProduct(selectedProduct.getId());
                loadProducts();
                clearFields();
                showStatus("✓ Product deleted successfully", false);
            } catch (DataNotFoundException e) {
                showStatus("✗ Error: " + e.getMessage(), true);
            } catch (DAOException e) {
                showStatus("✗ Database Error: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();

        try {
            productList.clear();
            productList.addAll(productService.searchProducts(keyword));
            updateTotalProductsLabel();
            showStatus("Found " + productList.size() + " products", false);
        } catch (DAOException e) {
            showStatus("Error: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
        loadProducts();
    }

    private Product createProductFromFields() {
        Product product = new Product();
        product.setName(nameField.getText().trim());
        product.setReference(referenceField.getText().trim());
        product.setDescription(descriptionArea.getText().trim());
        product.setLocation(locationField.getText().trim());
        product.setIsActive(activeCheckBox.isSelected());

        try {
            product.setQuantity(Integer.parseInt(quantityField.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a valid integer.");
        }

        try {
            product.setPrice(Double.parseDouble(priceField.getText().trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a valid number.");
        }

        return product;
    }

    private void populateFields(Product product) {
        nameField.setText(product.getName());
        referenceField.setText(product.getReference());
        descriptionArea.setText(product.getDescription());
        quantityField.setText(String.valueOf(product.getQuantity()));
        priceField.setText(String.valueOf(product.getPrice()));
        locationField.setText(product.getLocation());
        activeCheckBox.setSelected(product.getIsActive());
    }

    private void clearFields() {
        nameField.clear();
        referenceField.clear();
        descriptionArea.clear();
        quantityField.clear();
        priceField.clear();
        locationField.clear();
        activeCheckBox.setSelected(true);
        searchField.clear();

        selectedProduct = null;
        productTable.getSelectionModel().clearSelection();

        saveButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void updateTotalProductsLabel() {
        totalProductsLabel.setText("Total Products: " + productService.countProducts());
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ?
                "-fx-text-fill: #e74c3c; -fx-font-weight: bold;" :
                "-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }
}
