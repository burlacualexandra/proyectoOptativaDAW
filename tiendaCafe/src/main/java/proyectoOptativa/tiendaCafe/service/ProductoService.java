package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.ProductoCrearDTO;
import proyectoOptativa.tiendaCafe.dto.ProductoFiltroDTO;
import proyectoOptativa.tiendaCafe.exception.ConflictoException;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.exception.SolicitudInvalidaException;
import proyectoOptativa.tiendaCafe.model.Categoria;
import proyectoOptativa.tiendaCafe.model.Producto;
import proyectoOptativa.tiendaCafe.model.TipoProducto;
import proyectoOptativa.tiendaCafe.repositories.CategoriaRepository;
import proyectoOptativa.tiendaCafe.repositories.ProductoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private CategoriaService categoriaService;
    @Autowired
    private CategoriaRepository categoriaRepository;

    private void anadirCafe(String origen, String formato, String precio, Integer stock, Boolean destacado){
        Integer categoriaId;
        Integer gramos;
        String formatoText;

        switch (formato) {
            case "molido":
                categoriaId = 1;
                gramos = 250;
                formatoText = "molido";
                break;
            case "grano":
                categoriaId = 2;
                gramos = 500;
                formatoText = "grano";
                break;
            default:
                categoriaId = 3;
                gramos = 55;
                formatoText = "cápsula";
                break;
        }
        ProductoCrearDTO productoCrearDTO = new ProductoCrearDTO();
        productoCrearDTO.setNombre("Café " + origen + " " + formato);
        productoCrearDTO.setDescripcion("Café de origen " + origen + " " + formatoText);
        productoCrearDTO.setPrecio(new BigDecimal(precio));
        productoCrearDTO.setStock(stock);
        productoCrearDTO.setCategoriaId(categoriaId);
        productoCrearDTO.setImagenUrl("/img/cafe-" + origen.toLowerCase() +  "-" + formato + ".png");
        productoCrearDTO.setDestacado(destacado);
        productoCrearDTO.setGramos(gramos);
        productoCrearDTO.setTipoProducto(TipoProducto.CAFE);
        productoCrearDTO.setFormato(formato);
        crearProducto(productoCrearDTO);
    }

    public void cargarProductosIniciales(){
        if(productoRepository.count() == 0){
            anadirCafe("Brasil", "molido", "8.90", 50, true);
            anadirCafe("Brasil", "grano", "13.50", 40, true);
            anadirCafe("Brasil", "capsulas", "5.50", 90, false);

            anadirCafe("Sumatra", "molido", "9.90", 10, true);
            anadirCafe("Sumatra", "grano", "17.50", 90, false);
            anadirCafe("Sumatra", "capsulas", "5.50", 15, false);

            anadirCafe("Rwanda", "molido", "10.90", 30, true);
            anadirCafe("Rwanda", "grano", "12.50", 34, true);
            anadirCafe("Rwanda", "capsulas", "4.50", 20, false);

            anadirCafe("Colombia", "molido", "10.90", 30, true);
            anadirCafe("Colombia", "grano", "12.50", 34, true);
            anadirCafe("Colombia", "capsulas", "4.50", 20, false);
        }
    }

    //generamos un SKU unico - las tres primeras letras en mayúsculas, con lso gramos que tiene, si no tiene que ponga 0, y el id
    private String generarSku(ProductoCrearDTO dto, int id) {
        return String.format("%s-%d-%03d", dto.getTipoProducto().name().substring(0, 3).toUpperCase(),
                dto.getGramos() != null ? dto.getGramos() : 0, id);
    }

    // ver los detalles de un producto activo
   public Producto verDetallesProducto(Integer id) {
        Producto encontrado = buscarProductoPorId(id);
        if (encontrado == null || !encontrado.isActivo()) {
          throw new RecursoNoEncontradoException("Producto no encontrado");
        }

        return encontrado;

    }

    // ver prouctos destacados
    public List<Producto> verDestacados() {
        List<Producto> destacados = new ArrayList<>();
        for (Producto producto : productoRepository.findAll()) {
            if (producto.isDestacado() && producto.isActivo()) {
                destacados.add(producto);
            }
        }
        return destacados;
    }

    // listamos todos los productos incluidos los retirados
    public List<Producto> listarTodosProductos() {
            return productoRepository.findAll();
    }

    //Crear producto
    public Producto crearProducto(ProductoCrearDTO producto) {

        if(producto.getNombre() == null || producto.getNombre().isBlank()){
            throw new SolicitudInvalidaException("El nombre del producto es obligatorio");
        }

        if(producto.getTipoProducto() == null){
            throw new SolicitudInvalidaException("El tipo del producto es obligatorio");

        }
        if(producto.getCategoriaId() == null || !categoriaService.existeCategoria(producto.getCategoriaId())) {
            throw new SolicitudInvalidaException("La categoría del producto es obligatoria o no existe");

        }

        if(producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0){
            throw new SolicitudInvalidaException("El precio del producto tiene que ser mayor que cero");
        }
        if(producto.getStock() == null || producto.getStock() < 0){
            throw new SolicitudInvalidaException("El stock del producto no puede ser negativo");

        }
        if(producto.getGramos() != null && producto.getGramos() <= 0){
            throw new SolicitudInvalidaException("Los gramos del producto tiene que ser mayor que cero");

        }

        Producto productoNuevo = new Producto();
        productoNuevo.setSku("TEMP-" + UUID.randomUUID().toString().substring(0, 8));

        Categoria categoria = categoriaRepository.findById(producto.getCategoriaId())
                        .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrado"));


        productoNuevo.setNombre(producto.getNombre());
        productoNuevo.setPrecio(producto.getPrecio());
        productoNuevo.setStock(producto.getStock());
        productoNuevo.setCategoria(categoria);
        productoNuevo.setDescripcion(producto.getDescripcion());
        productoNuevo.setImagenUrl(producto.getImagenUrl());
        productoNuevo.setGramos(producto.getGramos());
        productoNuevo.setTipoProducto(producto.getTipoProducto());
        productoNuevo.setFormato(producto.getFormato());
        productoNuevo.setActivo(true);
        productoNuevo.setDestacado(producto.isDestacado());
        productoNuevo.setFechaCreacion(LocalDate.now());

        Producto guardado = productoRepository.save(productoNuevo);
        guardado.setSku(generarSku(producto, guardado.getId()));

        return productoRepository.save(guardado);
    }

    //buscar producto por ID
    public Producto buscarProductoPorId(Integer id) {
        if (id == null) {
            throw new RecursoNoEncontradoException("El producto no existe");
        }
        return productoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    //Listamos los productos activos
    public List<Producto> listarProductos() {
        List<Producto> productosActivos = new ArrayList<>();
        for (Producto producto : productoRepository.findAll()) {
            if (producto.isActivo()) {
                productosActivos.add(producto);
            }
        }
        return productosActivos;
    }

    //actualizar productos
    public Producto actualizarProducto(ProductoCrearDTO producto, Integer id) {
        Producto existe = verDetallesProducto(id);

        if(producto.getNombre() == null || producto.getNombre().isBlank()){
            throw new SolicitudInvalidaException("El nombre del producto es obligatorio");
        }
        if(producto.getTipoProducto() == null){
            throw new SolicitudInvalidaException("El tipo del producto es obligatorio");
        }
        if(producto.getCategoriaId() == null || !categoriaService.existeCategoria(producto.getCategoriaId())) {
            throw new SolicitudInvalidaException("La categoría del producto es obligatorio");
        }
        if(producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0){
            throw new SolicitudInvalidaException("El precio del producto tiene que ser mayor que cero");
        }
        if(producto.getStock() == null || producto.getStock() < 0){
            throw new SolicitudInvalidaException("El stock del producto no puede ser negativo");
        }
        if(producto.getGramos() != null && producto.getGramos() <= 0){
            throw new SolicitudInvalidaException("Los gramos del producto tiene que ser mayor que cero");
        }

        Categoria categoria = categoriaRepository.findById(producto.getCategoriaId())
                        .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrado"));

        existe.setNombre(producto.getNombre());
        existe.setDescripcion(producto.getDescripcion());
        existe.setCategoria(categoria);
        existe.setDestacado(producto.isDestacado());
        existe.setPrecio(producto.getPrecio());
        existe.setFormato(producto.getFormato());
        existe.setStock(producto.getStock());
        existe.setImagenUrl(producto.getImagenUrl());
        existe.setGramos(producto.getGramos());
        existe.setTipoProducto(producto.getTipoProducto());
        return productoRepository.save(existe);
    }

    //retirar producto
    public boolean retirarProducto(Integer id) {
        Producto existe = buscarProductoPorId(id);
        if (existe == null || !existe.isActivo()) {
            throw new RecursoNoEncontradoException("El producto no existe o está retirado");
        }
        existe.setActivo(false);
        productoRepository.save(existe);
        return true;
    }

    // modificar stock
    public Integer modificarStock(Integer id, Integer cantidad) {
        Producto encontrado = buscarProductoPorId(id);
        if (encontrado == null || !encontrado.isActivo()) {
            throw new RecursoNoEncontradoException("El producto no existe o está retirado");
        }
        if(cantidad == null || cantidad == 0){
            throw new SolicitudInvalidaException("La cantidad no puede estar vacía ni cero");
        }

        int nuevoStock = encontrado.getStock() + cantidad;
        if(nuevoStock < 0){
            throw new ConflictoException("El stock no puede ser negativo");
        }
        encontrado.setStock(nuevoStock);
        productoRepository.save(encontrado);
        return encontrado.getStock();
    }

    // activar un producto retirado
    public boolean reactivarProducto(Integer id) {
        Producto encontrado = buscarProductoPorId(id);
        if(encontrado == null || encontrado.isActivo()){
            throw new RecursoNoEncontradoException("El producto no existe o ya está activo");
            }
        encontrado.setActivo(true);
        productoRepository.save(encontrado);
        return true;
    }

    public boolean hayProductoEnCategoria(Integer categoriaId) {
        for (Producto producto : productoRepository.findAll()) {
            if(producto.getCategoria().getId().equals(categoriaId)){
                return true;
            }
        }
        return false;
    }

    //filtros de busqueda
    public List<Producto> filtrarProductos(ProductoFiltroDTO productoFiltroDTO) {
        if(productoFiltroDTO.getPrecioMin() != null && productoFiltroDTO.getPrecioMax() != null && productoFiltroDTO.getPrecioMin().compareTo(productoFiltroDTO.getPrecioMax()) > 0){
            throw new SolicitudInvalidaException("El precio mínimo no puede ser superior al precio máximo");
        }
            Comparator<Producto> comparador;
            switch(productoFiltroDTO.getOrden() == null ? "NOMBRE" : productoFiltroDTO.getOrden()){

            case "NOMBRE":
                comparador = Comparator.comparing(Producto::getNombre);
                break;
            case "PRECIO":
                comparador = Comparator.comparing(Producto::getPrecio);
                break;
            case "NOVEDAD":
                comparador = Comparator.comparing(Producto::getFechaCreacion);
                break;
            default:
                comparador = Comparator.comparing(Producto::getNombre);
            }

             if("DESC".equals(productoFiltroDTO.getDireccion())){

                comparador = comparador.reversed();
            }

            List<Producto> resultado = productoRepository.findAll().stream()
                    .filter(Producto::isActivo)
                    .filter(producto -> productoFiltroDTO.getCategoriaId() == null || producto.getCategoria().getId().equals(productoFiltroDTO.getCategoriaId()))
                    .filter(producto -> productoFiltroDTO.getQ() == null || producto.getNombre().toLowerCase().contains(productoFiltroDTO.getQ().toLowerCase()) || producto.getDescripcion() != null && producto.getDescripcion().toLowerCase().contains(productoFiltroDTO.getQ().toLowerCase()))
                    .filter(producto -> productoFiltroDTO.getPrecioMin() == null || producto.getPrecio().compareTo(productoFiltroDTO.getPrecioMin()) >= 0)
                    .filter(producto -> productoFiltroDTO.getPrecioMax() == null || producto.getPrecio().compareTo(productoFiltroDTO.getPrecioMax()) <= 0)
                    .filter(producto -> productoFiltroDTO.getSoloDisponibles() == null || !productoFiltroDTO.getSoloDisponibles() || producto.getStock() > 0)
                    .filter(producto -> productoFiltroDTO.getFormato() == null || producto.getFormato().equalsIgnoreCase(productoFiltroDTO.getFormato()))

                    .sorted(comparador)
                    .toList();

        return resultado;
    }
}

