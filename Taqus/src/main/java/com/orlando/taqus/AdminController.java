package com.orlando.taqus;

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
import javafx.stage.Stage;

public class AdminController {

    // --- Empleado ---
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

    // --- Producto ---
    @FXML
    private TextField txtNombreProd;
    @FXML
    private TextField txtPrecioProd;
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
            }
        });
        cargarEmpleados("");
        cargarProductos("");
    }

    private void cargarEmpleados(String filtro) {
        datosEmpleados.clear();
        String sql = "select e.id_empleado, u.id_usuario, e.nombre, u.username, u.password, u.tipo "
                + "from Empleado e " //para empleado variable e
                + "INNER JOIN Usuario u ON e.id_usuario = u.id_usuario "
                + "where e.nombre LIKE ? OR u.username LIKE ? "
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
                }//while
            }
            lblEstadoEmp.setText("Total: " + datosEmpleados.size());
        } catch (SQLException e) {
            lblEstadoEmp.setText("Error al cargar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    /// insertar empleado
    @FXML
    private void insertarEmpleado() {
        String nombre = txtNombreEmp.getText().trim();
        String user = txtUserEmp.getText().trim();
        String pass = txtPassEmp.getText().trim();
        String tipo = cmbTipoEmp.getValue();
        if (nombre.isEmpty() || user.isEmpty() || pass.isEmpty() || tipo == null) {
            lblEstadoEmp.setText("Completa nombre, user, passw y tipo/puesto.");
            return;
        }
        String sqlUser = "insert into Usuario (username, password, tipo) values (?, ?, ?);";
        String sqlEmp = "insert into Empleado (id_usuario, nombre, fecha_nacimiento) values (?, ?, '2000-01-01');";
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

    ///////7 modifica empleado ////////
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
            lblEstadoEmp.setText("No dejes campos vacíos");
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
            lblEstadoEmp.setText("Empleado modificado.");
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

    //// eliminar EMpleado
    @FXML
    private void eliminarEmpleado() {
        if (empleadoSeleccionado == null) {
            lblEstadoEmp.setText("Selecciona un empleado de la tabla");
            return;
        }

        String sqlEmp = "delete from Empleado where id_empleado=?";
        String sqlUser = "delete from Usuario where id_usuario=?";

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
                if (conn != null) {//si la conexion no ah fallado
                    conn.rollback();
                }
            } catch (SQLException ignored) {
            }
            lblEstadoEmp.setText("No se pudo eliminar (revisar ventas)");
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

    ////////////////////////////    prodcutos   ///////////////////////////////////
    private void cargarProductos(String filtro) {
        datosProductos.clear();
        String qry = "select id_producto, nombre, precio from Producto where nombre like ? ORDER BY id_producto ASC;";

        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(qry)) {
            ps.setString(1, "%" + filtro + "%"); //ordenamos
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datosProductos.add(new ProductoItem(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getDouble("precio")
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

    //// insertar producto //////
    
    @FXML
    private void insertarProducto() {
        String nombre = txtNombreProd.getText().trim();
        String precioStr = txtPrecioProd.getText().trim();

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

        String sql = "INSERT INTO Producto (nombre, precio) VALUES (?, ?);";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setDouble(2, precio);
            ps.executeUpdate();
            limpiar();
            cargarProductos("");
            lblEstadoProd.setText("Producto insertado");
        } catch (SQLException e) {
            lblEstadoProd.setText("Error al insertar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    //// modificar producto ////////////
    @FXML
    private void modificarProducto() {
        if (productoSeleccionado == null) {
            lblEstadoProd.setText("Primero selecciona un producto de la tabla");
            return;
        }

        String nombre = txtNombreProd.getText().trim();
        String precioStr = txtPrecioProd.getText().trim();
        if (nombre.isEmpty() || precioStr.isEmpty()) {
            lblEstadoProd.setText("Completa el nombre y precio");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            lblEstadoProd.setText("Precio no valido");
            return;
        }

        String qry = "update Producto set nombre=?, precio=? where id_producto=?";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(qry)) {
            ps.setString(1, nombre);
            ps.setDouble(2, precio);
            ps.setInt(3, productoSeleccionado.getIdP());
            ps.executeUpdate();
            limpiar();
            cargarProductos("");
            lblEstadoProd.setText("Producto modificado");
        } catch (SQLException e) {
            lblEstadoProd.setText("Error al modificar: " + e.getMessage());
        } finally {
            bd.desconectar();
        }
    }

    ////////eliminar prodictp /////////
    @FXML
    private void eliminarProducto() {
        if (productoSeleccionado == null) {
            lblEstadoProd.setText("Primero selecciona un producto de la tabla");
            return;
        }

        String sql = "delete from Producto where id_producto=?";
        BDConexion bd = new BDConexion();
        try (Connection conn = bd.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoSeleccionado.getIdP());
            ps.executeUpdate();
            limpiar();
            cargarProductos("");
            lblEstadoProd.setText("Producto eliminado");
        } catch (SQLException e) {
            lblEstadoProd.setText("No se pudo eliminar (revisar ventas)");
        } finally {
            bd.desconectar();
        }
    }

    
    @FXML private void limpiarP(){
        txtBuscarProd.clear();
        limpiar();
        buscarProducto();
    }

    
    

    @FXML private void limpiarE(){
        txtBuscarEmp.clear();
        limpiarCamposEmpleado();
        buscarEmpleado();
    }

    @FXML
    private void buscarProducto() {
        cargarProductos(txtBuscarProd.getText().trim());
    }

    private void limpiar() {
        txtNombreProd.clear();
        txtPrecioProd.clear();
        txtBuscarProd.clear();
        productoSeleccionado = null;
        tablaProductos.getSelectionModel().clearSelection();
    }

    //////////////////////  sesion  ///////////////////////////77
    @FXML
    private void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/orlando/taqus/primary.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnCerrarSesion.getScene().getWindow();
            stage.setTitle("Tacos Los Taqus - Iniciar Sesion");
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            lblEstadoEmp.setText("Error al volver el login: " + e.getMessage());
        }
    }

    /////////////////////////   tabla empleaod  //////////////////////////////////////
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

        public ProductoItem(int idP, String nombre, double precio) {
            this.idP = idP;
            this.nombre = nombre;
            this.precio = precio;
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
    }//producto

    //limpiar
}
