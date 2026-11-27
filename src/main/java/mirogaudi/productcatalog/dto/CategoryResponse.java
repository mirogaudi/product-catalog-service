package mirogaudi.productcatalog.dto;

public record CategoryResponse(
    Long id,
    String name,
    Long parentId
) {
}
