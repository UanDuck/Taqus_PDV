package com.orlando.taqus;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.image.ImageView;

public class AdminController {

    @FXML
    private TextField txtNombreEmp;
    @FXML
    private TextField txtUserEmp;
    @FXML
    private PasswordField txtPassEmp;
    @FXML
    private ComboBox<String> cmbTipoEmp;
    @FXML
    private TextField txtBuscarEmp;
    @FXML
    private Label lblEstadoEmp;
    @FXML
    private TableView<EmpleadoFila> tablaEmpleados;
    @FXML
    private TableColumn<EmpleadoFila, Integer> colEmpId;
    @FXML
    private TableColumn<EmpleadoFila, String> colEmpNombre;
    @FXML
    private TableColumn<EmpleadoFila, String> colEmpUser;
    @FXML
    private TableColumn<EmpleadoFila, String> colEmpPass;
    @FXML
    private TableColumn<EmpleadoFila, String> colEmpTipo;
    @FXML
    private TextField txtNombreProd;
    @FXML
    private TextField txtPrecioProd;
    @FXML
    private TextField txtImagenProd;
    @FXML
    private Button btnElegirImagen;
    @FXML
    private TextField txtBuscarProd;
    @FXML
    private Label lblEstadoProd;
    @FXML
    private TableView<ProductoItem> tablaProductos;
    @FXML
    private TableColumn<ProductoItem, Integer> colProdId;
    @FXML
    private TableColumn<ProductoItem, String> colProdNombre;
    @FXML
    private TableColumn<ProductoItem, Double> colProdPrecio;
    @FXML
    private Button btnCerrarSesion;
    @FXML
    private TableColumn<ProductoItem, ImageView> colProdImagen;

    private final ObservableList<EmpleadoFila> datosEmpleados = FXCollections.observableArrayList();
    private final ObservableList<ProductoItem> datosProductos = FXCollections.observableArrayList();
    private EmpleadoFila empleadoSeleccionado;
    private ProductoItem productoSeleccionado;

    @FXML
    public void initialize() {
        cmbTipoEmp.setItems(FXCollections.observableArrayList("MESERO", "ADMIN"));
        cmbTipoEmp.getSelectionModel().selectFirst();

        colEmpId.setCellValueFactory(new PropertyValueFactory<>("idEmpleado"));
        colEmpNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmpUser.setCellValueFactory(new PropertyValueFactory<>("user"));
        colEmpPass.setCellValueFactory(new PropertyValueFactory<>("passw"));
        colEmpTipo.setCellValueFactory(new PropertyValueFactory<>("tipoPuesto"));
        tablaEmpleados.setItems(datosEmpleados);

        colProdId.setCellValueFactory(new PropertyValueFactory<>("idP"));
        colProdNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colProdPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        tablaProductos.setItems(datosProductos);
        colProdImagen.setCellValueFactory(cellData -> {
            ImageView view = new ImageView(cargarImagenProducto(cellData.getValue().getRutaImagen()));
            view.setFitWidth(44);
            view.setFitHeight(44);
            view.setPreserveRatio(true);
            return new SimpleObjectProperty<>(view);
        });
        tablaEmpleados.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            empleadoSeleccionado = newVal;
            if (newVal != null) {
                txtNombreEmp.setText(newVal.getNombre());
                txtUserEmp.setText(newVal.getUser());
                txtPassEmp.setText(newVal.getPassw());
                cmbTipoEmp.setValue(newVal.getTipoPuesto());
            }
        });

        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            productoSeleccionado = newVal;
            if (newVal != null) {
                txtNombreProd.setText(newVal.getNombre());
                txtPrecioProd.setText("" + newVal.getPrecio());
                txtImagenProd.setText(newVal.getRutaImagen() != null ? newVal.getRutaImagen() : "");
            }
        });

        cargarEmpleados("");
        cargarProductos("");
    }

    // ==================== EMPLEADOS ====================
    private void cargarEmpleados(String filtro) {
        datosEmpleados.clear();
        String sql = "SELECT e.id_empleado, u.id_usuario, e.nombre, u.username, u.password, u.tipo "
                + "FROM Empleado e "
                + "INNER JOIN Usuario u ON e.id_usuario = u.id_usuario "
                + "WHERE e.nombre LIKE ? OR u.username LIKE ? "
                + "ORDER BY e.id_empleado ASC;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String patron = "%" + filtro + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datosEmpleados.add(new EmpleadoFila(
                            rs.getInt("id_empleado"),
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("tipo")
                    ));
                }
            }
            lblEstadoEmp.setText("Total: " + datosEmpleados.size());
        } catch (SQLException e) {
            lblEstadoEmp.setText("Error al cargar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void insertarEmpleado() {
        String nombre = txtNombreEmp.getText().trim();
        String user = txtUserEmp.getText().trim();
        String pass = txtPassEmp.getText().trim();
        String tipo = cmbTipoEmp.getValue();

        if (nombre.isEmpty() || user.isEmpty() || pass.isEmpty() || tipo == null) {
            lblEstadoEmp.setText("Completa nombre, user, passw y tipo/puesto");
            return;
        }

        String sqlUser = "INSERT INTO Usuario (username, password, tipo) VALUES (?, ?, ?)";
        String sqlEmp = "INSERT INTO Empleado (id_usuario, nombre, fecha_nacimiento) VALUES (?, ?, '2000-01-01')";

        BDConexion bd = new BDConexion();
        Connection conn = bd.conectar();
        try {
            conn.setAutoCommit(false);
            int idUsuarioGenerado;

            try (PreparedStatement psU = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                psU.setString(1, user);
                psU.setString(2, pass);
                psU.setString(3, tipo);
                psU.executeUpdate();

                try (ResultSet keys = psU.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo id_usuario");
                    }
                    idUsuarioGenerado = keys.getInt(1);
                }
            }

            try (PreparedStatement psE = conn.prepareStatement(sqlEmp)) {
                psE.setInt(1, idUsuarioGenerado);
                psE.setString(2, nombre);
                psE.executeUpdate();
            }

            conn.commit();
            limpiarCamposEmpleado();
            cargarEmpleados("");
            lblEstadoEmp.setText("Empleado insertado");
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            lblEstadoEmp.setText("Error al insertar: " + e.getMessage());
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
    private void modificarEmpleado() {
        if (empleadoSeleccionado == null) {
            lblEstadoEmp.setText("Selecciona un empleado de la tabla");
            return;
        }

        String nombre = txtNombreEmp.getText().trim();
        String user = txtUserEmp.getText().trim();
        String pass = txtPassEmp.getText().trim();
        String tipo = cmbTipoEmp.getValue();
        if (nombre.isEmpty() || user.isEmpty() || pass.isEmpty() || tipo == null) {
            lblEstadoEmp.setText("No dejes campos vacios");
            return;
        }

        String sqlUser = "update Usuario set username=?, password=?, tipo=? where id_usuario=?";
        String sqlEmp = "update Empleado set nombre=? where id_empleado=?";

        BDConexion bd = new BDConexion();
        Connection conn = bd.conectar();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement psU = conn.prepareStatement(sqlUser)) {
                psU.setString(1, user);
                psU.setString(2, pass);
                psU.setString(3, tipo);
                psU.setInt(4, empleadoSeleccionado.getIdUsuario());
                psU.executeUpdate();
            }
            try (PreparedStatement psE = conn.prepareStatement(sqlEmp)) {
                psE.setString(1, nombre);
                psE.setInt(2, empleadoSeleccionado.getIdEmpleado());
                psE.executeUpdate();
            }
            conn.commit();
            limpiarCamposEmpleado();
            cargarEmpleados("");
            lblEstadoEmp.setText("Empleado modificado");
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            lblEstadoEmp.setText("Error al modificar: " + e.getMessage());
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
    private void eliminarEmpleado() {
        if (empleadoSeleccionado == null) {
            lblEstadoEmp.setText("Selecciona un empleado de la tabla");
            return;
        }

        String sqlEmp = "from from Empleado where id_empleado=?";
        String sqlUser = "from from Usuario where id_usuario=?";

        BDConexion bd = new BDConexion();
        Connection conn = bd.conectar();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement psE = conn.prepareStatement(sqlEmp)) {
                psE.setInt(1, empleadoSeleccionado.getIdEmpleado());
                psE.executeUpdate();
            }
            try (PreparedStatement psU = conn.prepareStatement(sqlUser)) {
                psU.setInt(1, empleadoSeleccionado.getIdUsuario());
                psU.executeUpdate();
            }
            conn.commit();
            limpiarCamposEmpleado();
            cargarEmpleados("");
            lblEstadoEmp.setText("Empleado eliminado");
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            lblEstadoEmp.setText("No se pudo eliminar (revisr ventas asociadas)");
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
    private void buscarEmpleado() {
        cargarEmpleados(txtBuscarEmp.getText().trim());
    }

    private void limpiarCamposEmpleado() {
        txtNombreEmp.clear();
        txtUserEmp.clear();
        txtPassEmp.clear();
        txtBuscarEmp.clear();
        empleadoSeleccionado = null;
        tablaEmpleados.getSelectionModel().clearSelection();
    }

    @FXML
    private void limpiarE() {
        txtBuscarEmp.clear();
        limpiarCamposEmpleado();
        buscarEmpleado();
    }

    //====================  PRODUCTOS ====================
    private Image cargarImagenProducto(String rutaImagen) {
        if (rutaImagen != null && !rutaImagen.trim().isEmpty()) {
            File archivo = new File(rutaImagen.trim());
            if (archivo.exists() && archivo.isFile()) {
                return new Image(archivo.toURI().toString(), 44, 44, true, true);
            }
        }
        var stream = getClass().getResourceAsStream("/Taqus512.png");
        return stream != null ? new Image(stream, 44, 44, true, true) : null;
    }

    @FXML
    private void elegirImagenProducto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar imagen del producto");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg")
        );

        File archivo = fileChooser.showOpenDialog(txtImagenProd.getScene().getWindow());
        if (archivo != null) {
            txtImagenProd.setText(archivo.getAbsolutePath());
        }
    }

    private void cargarProductos(String filtro) {
        datosProductos.clear();
        String sql = "select id_producto, nombre, precio, imagen from Producto where nombre like ? ORDER BY id_producto ASC;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datosProductos.add(new ProductoItem(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getDouble("precio"),
                            rs.getString("imagen")
                    ));
                }
            }
            lblEstadoProd.setText("Total: " + datosProductos.size());
        } catch (SQLException e) {
            lblEstadoProd.setText("Error al cargar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void insertarProducto() {
        String nombre = txtNombreProd.getText().trim();
        String precioStr = txtPrecioProd.getText().trim();
        String imagen = txtImagenProd.getText().trim();

        if (nombre.isEmpty() || precioStr.isEmpty()) {
            lblEstadoProd.setText("Completa nombre y precio.");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            lblEstadoProd.setText("Precio inválido.");
            return;
        }

        String sql = "INSERT INTO Producto (nombre, precio, imagen) VALUES (?, ?, ?);";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setDouble(2, precio);
            ps.setString(3, imagen.isEmpty() ? null : imagen);
            ps.executeUpdate();

            limpiarCamposProducto();
            cargarProductos("");
            lblEstadoProd.setText("Producto insertado.");
        } catch (SQLException e) {
            lblEstadoProd.setText("Error al insertar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void modificarProducto() {
        if (productoSeleccionado == null) {
            lblEstadoProd.setText("Selecciona un producto de la tabla.");
            return;
        }

        String nombre = txtNombreProd.getText().trim();
        String precioStr = txtPrecioProd.getText().trim();
        String imagen = txtImagenProd.getText().trim();

        if (nombre.isEmpty() || precioStr.isEmpty()) {
            lblEstadoProd.setText("Completa nombre y precio.");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            lblEstadoProd.setText("Precio inválido.");
            return;
        }

        String sql = "UPDATE Producto SET nombre = ?, precio = ?, imagen = ? WHERE id_producto = ?;";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setDouble(2, precio);
            ps.setString(3, imagen.isEmpty() ? null : imagen);
            ps.setInt(4, productoSeleccionado.getIdP());
            ps.executeUpdate();

            limpiarCamposProducto();
            cargarProductos("");
            lblEstadoProd.setText("Producto modificado.");
        } catch (SQLException e) {
            lblEstadoProd.setText("Error al modificar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void eliminarProducto() {
        if (productoSeleccionado == null) {
            lblEstadoProd.setText("Selecciona un producto de la tabla.");
            return;
        }

        String sql = "DELETE FROM Producto WHERE id_producto = ?;";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoSeleccionado.getIdP());
            ps.executeUpdate();

            limpiarCamposProducto();
            cargarProductos("");
            lblEstadoProd.setText("Producto eliminado.");
        } catch (SQLException e) {
            lblEstadoProd.setText("No se pudo eliminar (revisa ventas asociadas).");
        } finally {
            bd.desconectar();
        }
    }

    @FXML
    private void buscarProducto() {
        cargarProductos(txtBuscarProd.getText().trim());
    }

    private void limpiarCamposProducto() {
        txtNombreProd.clear();
        txtPrecioProd.clear();
        txtImagenProd.clear();
        txtBuscarProd.clear();
        productoSeleccionado = null;
        tablaProductos.getSelectionModel().clearSelection();
    }

    @FXML
    private void limpiarP() {
        txtBuscarProd.clear();
        limpiarCamposProducto();
        buscarProducto();
    }

    //==================== SESION ====================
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
            stage.setTitle("Tacos Los Taqus - Iniciar Sesion");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            lblEstadoEmp.setText("Error al volver al login: " + e.getMessage());
        }
    }

    //==================== CLASES DE TABLA ====================
    public static class EmpleadoFila {

        private final int idEmpleado;
        private final int idUsuario;
        private final String nombre;
        private final String user;
        private final String passw;
        private final String tipoPuesto;

        public EmpleadoFila(int idEmpleado, int idUsuario, String nombre, String user, String passw, String tipoPuesto) {
            this.idEmpleado = idEmpleado;
            this.idUsuario = idUsuario;
            this.nombre = nombre;
            this.user = user;
            this.passw = passw;
            this.tipoPuesto = tipoPuesto;
        }

        public int getIdEmpleado() {
            return idEmpleado;
        }

        public int getIdUsuario() {
            return idUsuario;
        }

        public String getNombre() {
            return nombre;
        }

        public String getUser() {
            return user;
        }

        public String getPassw() {
            return passw;
        }

        public String getTipoPuesto() {
            return tipoPuesto;
        }
    }

    public static class ProductoItem {

        private final int idP;
        private final String nombre;
        private final double precio;
        private final String rutaImagen;

        public ProductoItem(int idP, String nombre, double precio, String rutaImagen) {
            this.idP = idP;
            this.nombre = nombre;
            this.precio = precio;
            this.rutaImagen = rutaImagen;
        }

        public int getIdP() {
            return idP;
        }

        public String getNombre() {
            return nombre;
        }

        public double getPrecio() {
            return precio;
        }

        public String getRutaImagen() {
            return rutaImagen;
        }
    }
}
