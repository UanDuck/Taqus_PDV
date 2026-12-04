package com.orlando.taqus;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class EmpleadoController {

    @FXML private Label lblEmpleado;
    @FXML private Button btnCerrarSesion;
    @FXML private ComboBox<MesaItem> cmbMesas;
    @FXML private ComboBox<ProductoItem> cmbProductos;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private Label lblEstadoVenta;
    @FXML private TableView<RenglonComanda> tablaComanda;
    @FXML private TableColumn<RenglonComanda, Integer> colCmdId;
    @FXML private TableColumn<RenglonComanda, String> colCmdNombre;
    @FXML private TableColumn<RenglonComanda, Double> colCmdPrecio;
    @FXML private TableColumn<RenglonComanda, Integer> colCmdCantidad;
    @FXML private TableColumn<RenglonComanda, Double> colCmdSubtotal;
    @FXML private Label lblTotal;
    @FXML private TableView<VentaItem> tablaHistorial;
    @FXML private TableColumn<VentaItem, Integer> colHistId;
    @FXML private TableColumn<VentaItem, String> colHistFecha;
    @FXML private TableColumn<VentaItem, Integer> colHistMesa;
    @FXML private TableColumn<VentaItem, String> colHistEmpleado;
    @FXML private TableColumn<VentaItem, Double> colHistTotal;
    @FXML private TilePane gridProductos;

    private final ObservableList<RenglonComanda> datosComanda = FXCollections.observableArrayList();
    private final ObservableList<VentaItem> datosHistorial = FXCollections.observableArrayList();
    private int idEmpleadoActivo = 1;
    private String nombreEmpleadoActivo = "Empleado";

    @FXML
    public void initialize() {
        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));

        colCmdId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colCmdNombre.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCmdPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colCmdCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colCmdSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaComanda.setItems(datosComanda);

        colHistId.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        colHistFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colHistMesa.setCellValueFactory(new PropertyValueFactory<>("idMesa"));
        colHistEmpleado.setCellValueFactory(new PropertyValueFactory<>("nombreEmpleado"));
        colHistTotal.setCellValueFactory(new PropertyValueFactory<>("montoTotal"));
        tablaHistorial.setItems(datosHistorial);

        cargarMesas();
        cargarProductos();
        cargarHistorial();
        actualizarTotal();
    }

    public void setUsuarioSesion(String username) {
        String sql = "SELECT e.id_empleado, e.nombre "
                   + "FROM Empleado e "
                   + "INNER JOIN Usuario u ON e.id_usuario = u.id_usuario "
                   + "WHERE u.username = ?;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idEmpleadoActivo = rs.getInt("id_empleado");
                    nombreEmpleadoActivo = rs.getString("nombre");
                } else {
                    nombreEmpleadoActivo = username;
                }
            }
        } catch (SQLException e) {
            nombreEmpleadoActivo = username;
        } finally {
            bd.desconectar();
        }
        lblEmpleado.setText("Atiende: " + nombreEmpleadoActivo);
    }

    private void cargarMesas() {
        ObservableList<MesaItem> mesas = FXCollections.observableArrayList();
        String sql = "SELECT id_mesa, capacidad, estado FROM Mesa ORDER BY id_mesa ASC;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mesas.add(new MesaItem(
                    rs.getInt("id_mesa"),
                    rs.getInt("capacidad"),
                    rs.getString("estado")
                ));
            }
            cmbMesas.setItems(mesas);
            if (!mesas.isEmpty()) {
                cmbMesas.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            lblEstadoVenta.setText("Error al cargar mesas: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    private void cargarProductos() {
        List<ProductoItem> productos = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, precio, imagen FROM Producto ORDER BY id_producto ASC;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(new ProductoItem(
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getDouble("precio"),
                    rs.getString("imagen")
                ));
            }
            cmbProductos.setItems(FXCollections.observableArrayList(productos));
            if (!productos.isEmpty()) {
                cmbProductos.getSelectionModel().selectFirst();
            }
            dibujarCardsProductos(productos);
        } catch (SQLException e) {
            lblEstadoVenta.setText("Error al cargar productos: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    private void dibujarCardsProductos(List<ProductoItem> productos) {
        if (gridProductos == null) {
            return;
        }
        gridProductos.getChildren().clear();

        for (int i = 0; i < productos.size(); i++) {
            ProductoItem p = productos.get(i);

            VBox card = new VBox(6);
            card.getStyleClass().add("product-card");
            card.setPrefWidth(130);

            Image img = cargarImagenProducto(p.getRutaImagen());
            ImageView imgView = new ImageView(img);
            imgView.setFitWidth(72);
            imgView.setFitHeight(72);
            imgView.setPreserveRatio(true);

            Label lblNombre = new Label(p.getNombre());
            lblNombre.getStyleClass().add("card-title");
            lblNombre.setWrapText(true);

            Label lblPrecio = new Label("$" + String.format("%.2f", p.getPrecio()));
            lblPrecio.getStyleClass().add("card-price");

            card.getChildren().addAll(imgView, lblNombre, lblPrecio);
            card.setOnMouseClicked(event -> agregarRenglonAComanda(p, spnCantidad.getValue()));

            gridProductos.getChildren().add(card);
        }
    }

    private Image cargarImagenProducto(String rutaImagen) {
        if (rutaImagen != null && !rutaImagen.trim().isEmpty()) {
            File archivo = new File(rutaImagen.trim());
            if (archivo.exists() && archivo.isFile()) {
                return new Image(archivo.toURI().toString(), 72, 72, true, true);
            }
        }
        var stream = getClass().getResourceAsStream("/Taqus512.png");
        return stream != null ? new Image(stream, 72, 72, true, true) : null;
    }

    private void agregarRenglonAComanda(ProductoItem prod, int cant) {
        if (prod == null || cant <= 0) {
            return;
        }

        for (int i = 0; i < datosComanda.size(); i++) {
            RenglonComanda r = datosComanda.get(i);
            if (r.getIdProducto() == prod.getIdProducto()) {
                r.setCantidad(r.getCantidad() + cant);
                tablaComanda.refresh();
                actualizarTotal();
                lblEstadoVenta.setText("");
                return;
            }
        }

        datosComanda.add(new RenglonComanda(prod.getIdProducto(), prod.getNombre(), prod.getPrecio(), cant));
        actualizarTotal();
        lblEstadoVenta.setText("");
    }

    @FXML
    private void agregarProducto() {
        ProductoItem prod = cmbProductos.getSelectionModel().getSelectedItem();
        agregarRenglonAComanda(prod, spnCantidad.getValue());
    }

    private void cargarHistorial() {
        datosHistorial.clear();
        String sql = "SELECT v.id_venta, v.fecha, v.id_mesa, e.nombre AS empleado, v.monto_total "
                   + "FROM Venta v "
                   + "INNER JOIN Empleado e ON v.id_empleado = e.id_empleado "
                   + "ORDER BY v.id_venta DESC;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datosHistorial.add(new VentaItem(
                    rs.getInt("id_venta"),
                    rs.getString("fecha"),
                    rs.getInt("id_mesa"),
                    rs.getString("empleado"),
                    rs.getDouble("monto_total")
                ));
            }
        } catch (SQLException e) {
            lblEstadoVenta.setText("Error al cargar historial: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void alternarEstadoMesa() {
        MesaItem mesa = cmbMesas.getSelectionModel().getSelectedItem();
        if (mesa == null) {
            return;
        }
        String nuevoEstado = "LIBRE".equalsIgnoreCase(mesa.getEstado()) ? "OCUPADA" : "LIBRE";
        String sql = "UPDATE Mesa SET estado = ? WHERE id_mesa = ?;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, mesa.getIdMesa());
            ps.executeUpdate();
            cargarMesas();
            lblEstadoVenta.setText("Mesa #" + mesa.getIdMesa() + " marcada como " + nuevoEstado);
        } catch (SQLException e) {
            lblEstadoVenta.setText("Error al cambiar estado de mesa: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void quitarProducto() {
        RenglonComanda sel = tablaComanda.getSelectionModel().getSelectedItem();
        if (sel != null) {
            datosComanda.remove(sel);
            actualizarTotal();
        }
    }

    @FXML
    private void cancelarComanda() {
        datosComanda.clear();
        actualizarTotal();
        lblEstadoVenta.setText("Servicio cancelado");
    }

    private double calcularTotal() {
        double total = 0.0;
        for (int i = 0; i < datosComanda.size(); i++) {
            total += datosComanda.get(i).getSubtotal();
        }
        return total;
    }

    private void actualizarTotal() {
        lblTotal.setText("TOTAL: $" + String.format("%.2f", calcularTotal()));
    }

    @FXML
    private void finalizarVenta() {
        MesaItem mesa = cmbMesas.getSelectionModel().getSelectedItem();
        if (mesa == null) {
            lblEstadoVenta.setText("Selecciona una mesa");
            return;
        }
        if (datosComanda.isEmpty()) {
            lblEstadoVenta.setText("Agrega al menos un producto al servicio");
            return;
        }

        double total = calcularTotal();
        String sqlVenta = "INSERT INTO Venta (id_mesa, id_empleado, monto_total) VALUES (?, ?, ?);";
        String sqlDetalle = "INSERT INTO Detalle_Venta (id_venta, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?);";
        String sqlMesa = "UPDATE Mesa SET estado = 'LIBRE' WHERE id_mesa = ?;";

        BDConexion bd = new BDConexion();
        Connection conn = bd.conectar();
        try {
            conn.setAutoCommit(false);
            int idVentaGenerada;

            try (PreparedStatement psV = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                psV.setInt(1, mesa.getIdMesa());
                psV.setInt(2, idEmpleadoActivo);
                psV.setDouble(3, total);
                psV.executeUpdate();

                try (ResultSet keys = psV.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se generó id_venta.");
                    }
                    idVentaGenerada = keys.getInt(1);
                }
            }

            try (PreparedStatement psD = conn.prepareStatement(sqlDetalle)) {
                for (int i = 0; i < datosComanda.size(); i++) {
                    RenglonComanda r = datosComanda.get(i);
                    psD.setInt(1, idVentaGenerada);
                    psD.setInt(2, r.getIdProducto());
                    psD.setInt(3, r.getCantidad());
                    psD.setDouble(4, r.getSubtotal());
                    psD.addBatch();
                }
                psD.executeBatch();
            }

            try (PreparedStatement psM = conn.prepareStatement(sqlMesa)) {
                psM.setInt(1, mesa.getIdMesa());
                psM.executeUpdate();
            }

            conn.commit();

            try {
                TicketPDF.generar(idVentaGenerada, mesa.getIdMesa(), nombreEmpleadoActivo, total, datosComanda);
            } catch (Exception exPdf) {
                lblEstadoVenta.setText("Venta guardada, pero error al crear PDF: " + exPdf.getMessage());
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Venta registrada");
            alert.setHeaderText(null);
            alert.setContentText("Venta #" + idVentaGenerada + " cobrada.\nTotal: $" + String.format("%.2f", total));
            alert.showAndWait();

            datosComanda.clear();
            actualizarTotal();
            cargarMesas();
            cargarHistorial();
            lblEstadoVenta.setText("Venta #" + idVentaGenerada + " registrada.");
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            lblEstadoVenta.setText("Error al cobrar: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ignored) {
            }
            bd.desconectar();
        }
    }

    @FXML
    private void refrescarHistorial() {
        cargarHistorial();
    }

    @FXML
    private void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/orlando/taqus/primary.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnCerrarSesion.getScene().getWindow();
            var iconStream = getClass().getResourceAsStream("/Taqus512.png");
            if (iconStream != null) {
                stage.getIcons().add(new Image(iconStream));
            }
            stage.setTitle("Tacos Los Taqus - Iniciar Sesión");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            lblEstadoVenta.setText("Error al volver al login: " + e.getMessage());
        }
    }

    public static class MesaItem {
        private final int idMesa;
        private final int capacidad;
        private final String estado;

        public MesaItem(int idMesa, int capacidad, String estado) {
            this.idMesa = idMesa;
            this.capacidad = capacidad;
            this.estado = estado;
        }

        public int getIdMesa() { return idMesa; }
        public int getCapacidad() { return capacidad; }
        public String getEstado() { return estado; }

        @Override
        public String toString() {
            return "Mesa #" + idMesa + " (" + estado + ")";
        }
    }

    public static class ProductoItem {
        private final int idProducto;
        private final String nombre;
        private final double precio;
        private final String rutaImagen;

        public ProductoItem(int idProducto, String nombre, double precio, String rutaImagen) {
            this.idProducto = idProducto;
            this.nombre = nombre;
            this.precio = precio;
            this.rutaImagen = rutaImagen;
        }

        public int getIdProducto() { return idProducto; }
        public String getNombre() { return nombre; }
        public double getPrecio() { return precio; }
        public String getRutaImagen() { return rutaImagen; }

        @Override
        public String toString() {
            return nombre + " - $" + String.format("%.2f", precio);
        }
    }

    public static class RenglonComanda {
        private final int idProducto;
        private final String nombreProducto;
        private final double precioUnitario;
        private int cantidad;
        private double subtotal;

        public RenglonComanda(int idProducto, String nombreProducto, double precioUnitario, int cantidad) {
            this.idProducto = idProducto;
            this.nombreProducto = nombreProducto;
            this.precioUnitario = precioUnitario;
            this.cantidad = cantidad;
            this.subtotal = precioUnitario * cantidad;
        }

        public int getIdProducto() { return idProducto; }
        public String getNombreProducto() { return nombreProducto; }
        public double getPrecioUnitario() { return precioUnitario; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
            this.subtotal = this.precioUnitario * cantidad;
        }
        public double getSubtotal() { return subtotal; }
    }

    public static class VentaItem {
        private final int idVenta;
        private final String fecha;
        private final int idMesa;
        private final String nombreEmpleado;
        private final double montoTotal;

        public VentaItem(int idVenta, String fecha, int idMesa, String nombreEmpleado, double montoTotal) {
            this.idVenta = idVenta;
            this.fecha = fecha;
            this.idMesa = idMesa;
            this.nombreEmpleado = nombreEmpleado;
            this.montoTotal = montoTotal;
        }

        public int getIdVenta() { return idVenta; }
        public String getFecha() { return fecha; }
        public int getIdMesa() { return idMesa; }
        public String getNombreEmpleado() { return nombreEmpleado; }
        public double getMontoTotal() { return montoTotal; }
    }
}