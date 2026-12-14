package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.assembler.ProductoModelAssembler;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.exception.ApiError;
import com.petsalud.backendpetsalud.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Administración de productos disponibles para la venta")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProductoModelAssembler assembler;

    @PostMapping
    @Operation(summary = "Agregar producto", description = "Crea un producto rechazando nombres duplicados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Producto duplicado o datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        return ResponseEntity.ok(assembler.toModel(nuevoProducto));
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Devuelve todos los productos con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de productos"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        List<EntityModel<Producto>> productos = productoService.listarProductos().stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por id", description = "Devuelve un producto con enlaces a su categoría y productos con stock bajo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Actualiza todos los campos editables de un producto.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Long id,
            @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(assembler.toModel(productoActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto. Si está referenciado en ventas devuelve 409.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Producto referenciado en ventas", content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categoria")
    @Operation(summary = "Listar productos por categoría", description = "Devuelve los productos que pertenecen a la categoría indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de productos de la categoría"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(
            @Parameter(description = "Categoría del producto", example = "Alimentos") @RequestParam String categoria) {
        List<EntityModel<Producto>> productos = productoService.listarProductosPorCategoria(categoria).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(categoria)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("coleccion")));
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Listar productos con stock bajo", description = "Devuelve los productos cuyo stock es menor que la cantidad indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de productos con stock bajo"),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(
            @Parameter(description = "Umbral de stock", example = "10") @RequestParam Integer cantidad) {
        List<EntityModel<Producto>> productos = productoService.listarProductosConStockBajo(cantidad).stream()
                .map(assembler::toModel)
                .toList();
        return ResponseEntity.ok(CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(cantidad)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("coleccion")));
    }
}
