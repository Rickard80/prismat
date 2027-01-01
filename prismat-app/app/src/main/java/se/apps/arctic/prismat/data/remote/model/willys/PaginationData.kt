package se.apps.arctic.prismat.data.remote.model.willys

data class PaginationData(
    val items: List<Item>,
    val links: Links,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int
)