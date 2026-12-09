function showAlert(message, type) {
    var html = '<div class="alert alert-' + type + ' alert-dismissible fade show shadow-sm" role="alert">'
        + message
        + '<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>';
    $('#alertBox').html(html);
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatPrice(value) {
    if (value === null || value === undefined) return '0 ₫';
    return Number(value).toLocaleString('vi-VN') + ' ₫';
}

function loadCategoryOptions(callback) {
    $.getJSON(contextPath + '/api/category', function (res) {
        var list = res && res.body ? res.body : res;
        var selects = $('.category-select');
        selects.empty();
        if (!list || list.length === 0) {
            selects.append('<option value="">-- Vui lòng tạo Category trước --</option>');
        } else {
            for (var i = 0; i < list.length; i++) {
                selects.append('<option value="' + list[i].categoryId + '">' + escapeHtml(list[i].categoryName) + '</option>');
            }
        }
        if (typeof callback === 'function') callback();
    });
}

function renderProducts(list) {
    var tbody = $('#productTableBody');
    tbody.empty();
    if (!list || list.length === 0) {
        tbody.append('<tr><td colspan="9" class="text-center py-4 text-muted">Chưa có sản phẩm nào.</td></tr>');
        return;
    }

    var rows = [];
    for (var i = 0; i < list.length; i++) {
        var p = list[i];
        var imgHtml = p.images
            ? '<img src="' + contextPath + '/admin/products/images/' + encodeURIComponent(p.images) + '" style="width:60px;height:60px;object-fit:cover;" class="rounded border" alt="product">'
            : '<span class="badge bg-secondary">No Image</span>';
        var cateName = (p.category && p.category.categoryName) ? p.category.categoryName : 'N/A';
        var cateId = (p.category && p.category.categoryId) ? p.category.categoryId : '';
        var statusBadge = Number(p.status) === 1
            ? '<span class="badge bg-success">Active</span>'
            : '<span class="badge bg-secondary">Inactive</span>';

        rows.push('<tr>');
        rows.push('<td class="ps-3 fw-semibold">' + p.productId + '</td>');
        rows.push('<td>' + imgHtml + '</td>');
        rows.push('<td><div class="fw-semibold">' + escapeHtml(p.productName) + '</div><div class="small text-muted">' + escapeHtml(p.description) + '</div></td>');
        rows.push('<td><span class="badge bg-info text-dark">' + escapeHtml(cateName) + '</span></td>');
        rows.push('<td class="fw-semibold text-danger">' + formatPrice(p.unitPrice) + '</td>');
        rows.push('<td>' + p.discount + '%</td>');
        rows.push('<td>' + p.quantity + '</td>');
        rows.push('<td>' + statusBadge + '</td>');
        rows.push('<td class="text-end pe-3">'
            + '<button type="button" class="btn btn-sm btn-outline-warning me-1 btn-edit-prod" '
            + 'data-id="' + p.productId + '" '
            + 'data-name="' + escapeHtml(p.productName) + '" '
            + 'data-cate="' + cateId + '" '
            + 'data-price="' + p.unitPrice + '" '
            + 'data-discount="' + p.discount + '" '
            + 'data-qty="' + p.quantity + '" '
            + 'data-status="' + p.status + '" '
            + 'data-desc="' + escapeHtml(p.description) + '">'
            + '<i class="fa fa-edit"></i></button>'
            + '<button type="button" class="btn btn-sm btn-outline-danger btn-delete-prod" '
            + 'data-id="' + p.productId + '">'
            + '<i class="fa fa-trash"></i></button>'
            + '</td>');
        rows.push('</tr>');
    }
    tbody.append(rows.join(''));
}

function loadProducts(keyword) {
    var url = keyword
        ? contextPath + '/api/product/search?name=' + encodeURIComponent(keyword) + '&page=0&size=50'
        : contextPath + '/api/product';

    $.getJSON(url, function (res) {
        var list = res && res.body ? (res.body.content || res.body) : res;
        renderProducts(list);
    }).fail(function () {
        showAlert('Không thể tải danh sách Product từ API.', 'danger');
    });
}

function showCreateProductModal() {
    $('#addProductForm')[0].reset();
    loadCategoryOptions(function () {
        bootstrap.Modal.getOrCreateInstance(document.getElementById('createProductModal')).show();
    });
}

$(document).ready(function () {
    loadCategoryOptions();
    loadProducts('');

    $('#btnSearchProduct').on('click', function () {
        loadProducts($('#searchProductInput').val().trim());
    });

    $('#searchProductInput').on('keypress', function (e) {
        if (e.which === 13) {
            loadProducts($(this).val().trim());
        }
    });

    $(document).on('click', '.btn-edit-prod', function () {
        var btn = $(this);
        loadCategoryOptions(function () {
            $('#up_productId').val(btn.data('id'));
            $('#up_productName').val(btn.data('name'));
            $('#up_categoryId').val(btn.data('cate'));
            $('#up_unitPrice').val(btn.data('price'));
            $('#up_discount').val(btn.data('discount'));
            $('#up_quantity').val(btn.data('qty'));
            $('#up_status').val(btn.data('status'));
            $('#up_description').val(btn.data('desc'));
            $('#up_imageFile').val('');
            bootstrap.Modal.getOrCreateInstance(document.getElementById('updateProductModal')).show();
        });
    });

    /* Add Product */
    $('#addProductForm').on('submit', function (e) {
        e.preventDefault();
        var formData = new FormData(this);

        $.ajax({
            url: contextPath + '/api/product/addProduct',
            type: 'POST',
            dataType: 'json',
            data: formData,
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('createProductModal')).hide();
                showAlert(res.message || 'Thêm Product thành công!', 'success');
                loadProducts($('#searchProductInput').val().trim());
            },
            error: function (xhr) {
                var msg = (xhr.responseJSON && xhr.responseJSON.message) ? xhr.responseJSON.message : 'Lỗi khi thêm Product!';
                showAlert(msg, 'danger');
            }
        });
    });

    /* Update Product */
    $('#updateProductForm').on('submit', function (e) {
        e.preventDefault();
        var formData = new FormData(this);

        $.ajax({
            url: contextPath + '/api/product/updateProduct',
            type: 'PUT',
            dataType: 'json',
            data: formData,
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('updateProductModal')).hide();
                showAlert(res.message || 'Cập nhật Product thành công!', 'success');
                loadProducts($('#searchProductInput').val().trim());
            },
            error: function (xhr) {
                var msg = (xhr.responseJSON && xhr.responseJSON.message) ? xhr.responseJSON.message : 'Lỗi khi cập nhật Product!';
                showAlert(msg, 'danger');
            }
        });
    });

    /* Delete Product */
    $(document).on('click', '.btn-delete-prod', function () {
        var id = $(this).data('id');
        var row = $(this).closest('tr');
        if (confirm('Bạn có chắc chắn muốn xóa Product ID = ' + id + ' không?')) {
            $.ajax({
                type: 'DELETE',
                url: contextPath + '/api/product/deleteProduct?productId=' + id,
                dataType: 'json',
                success: function (res) {
                    row.fadeOut(300, function () {
                        $(this).remove();
                        loadProducts($('#searchProductInput').val().trim());
                    });
                    showAlert(res.message || 'Đã xóa Product!', 'success');
                },
                error: function (xhr) {
                    var msg = (xhr.responseJSON && xhr.responseJSON.message) ? xhr.responseJSON.message : 'Không thể xóa Product!';
                    showAlert(msg, 'danger');
                }
            });
        }
    });
});
