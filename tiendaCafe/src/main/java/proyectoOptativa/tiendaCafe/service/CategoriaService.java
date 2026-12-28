package proyectoOptativa.tiendaCafe.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import proyectoOptativa.tiendaCafe.dto.CategoriaCrearDTO;
import proyectoOptativa.tiendaCafe.dto.CategoriaDTO;
import proyectoOptativa.tiendaCafe.exception.RecursoNoEncontradoException;
import proyectoOptativa.tiendaCafe.model.Categoria;
import proyectoOptativa.tiendaCafe.repositories.CategoriaRepository;
import java.util.List;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    // convertimos el modelo de la clase a dto
    private CategoriaDTO convertirModel(Categoria categoria) {
        CategoriaDTO categoriaDTO = new CategoriaDTO();
        categoriaDTO.setId(categoria.getId());
        categoriaDTO.setNombre(categoria.getNombre());
        categoriaDTO.setDescripcion(categoria.getDescripcion());
        categoriaDTO.setTipoProducto(categoria.getTipoProducto());
        return categoriaDTO;
    }

    // buscamos categoria por su id y si no existe devolvemos exception
    private Categoria buscarPorId(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
    }

    // listamos las categorias
    public List<CategoriaDTO> listar() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::convertirModel)
                .toList();
    }

    // para ver si la categoria existe o no
    public boolean existeCategoria(Integer id) {
        return categoriaRepository.existsById(id);
    }

    // para ver una categoria y si no existe devolvemos null
    public CategoriaDTO verCategoria(Integer id) {
        Categoria categoria = buscarPorId(id);
        return convertirModel(categoria);
    }

    // comprobamos si ya existe una categoria con ese nombre
    public boolean nombreExiste(String nombre, Integer idNo) {
        if(idNo==null){
            return categoriaRepository.existsByNombreIgnoreCase(nombre);
        }
        return categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, idNo);
    }

    // creamos la categoria
    public CategoriaDTO crearCategoria(CategoriaCrearDTO categoriaDTO) {
        Categoria categoria = new Categoria();
        categoria.setNombre(categoriaDTO.getNombre());
        categoria.setDescripcion(categoriaDTO.getDescripcion());
        categoria.setTipoProducto(categoriaDTO.getTipoProducto());
        Categoria guardada = categoriaRepository.save(categoria);
        return convertirModel(guardada);
    }

    // actualizamos la categoria
    public CategoriaDTO actualizarCategoria(Integer id, CategoriaCrearDTO categoriaDTO) {
        Categoria existe = buscarPorId(id);

        existe.setNombre(categoriaDTO.getNombre());
        existe.setDescripcion(categoriaDTO.getDescripcion());
        existe.setTipoProducto(categoriaDTO.getTipoProducto());
        Categoria actualizada = categoriaRepository.save(existe);

        return convertirModel(actualizada);
    }

    // eliminamos la categoria
    public boolean eliminarCategoria(Integer id) {
        if(!categoriaRepository.existsById(id)){
            throw new RecursoNoEncontradoException("Categoria no encontrada");
        }
        categoriaRepository.deleteById(id);
        return true;
    }
}
