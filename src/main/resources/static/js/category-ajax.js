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

function renderCategories(list) {
    var tbody = $('#categoryTableBody');
    tbody.empty();
    if (!list || list.length === 0) {
        tbody.append('<tr><td colspan="4" class="text-center py-4 text-muted">Chưa có danh mục nào.</td></tr>');
        return;
    }

    var rows = [];
    for (var i = 0; i < list.length; i++) {
        var item = list[i];
        var iconHtml = item.icon
            ? '<img src="' + contextPath + '/admin/categories/images/' + encodeURIComponent(item.icon) + '" style="width:60px;height:60px;object-fit:cover;" class="rounded border" alt="icon">'
            : '<span class="badge bg-secondary">No Icon</span>';

        rows.push('<tr>');
        rows.push('<td class="ps-3 fw-semibold">' + item.categoryId + '</td>');
        rows.push('<td>' + iconHtml + '</td>');
        rows.push('<td>' + escapeHtml(item.categoryName) + '</td>');
        rows.push('<td class="text-end pe-3">'
            + '<button type="button" class="btn btn-sm btn-outline-warning me-1 btn-edit-cate" '
            + 'data-id="' + item.categoryId + '" '
            + 'data-name="' + escapeHtml(item.categoryName) + '" '
            + 'data-icon="' + escapeHtml(item.icon || '') + '">'
            + '<i class="fa fa-edit"></i></button>'
            + '<button type="button" class="btn btn-sm btn-outline-danger btn-delete-cate" '
            + 'data-id="' + item.categoryId + '">'
            + '<i class="fa fa-trash"></i></button>'
            + '</td>');
        rows.push('</tr>');
    }
    tbody.append(rows.join(''));
}

function loadCategories(keyword) {
    var url = keyword
        ? contextPath + '/api/category/search?name=' + encodeURIComponent(keyword) + '&page=0&size=50'
        : contextPath + '/api/category';

    $.getJSON(url, function (res) {
        var list = res && res.body ? (res.body.content || res.body) : res;
        renderCategories(list);
    }).fail(function () {
        showAlert('Không thể tải danh sách Category từ API.', 'danger');
    });
}

function showCreateNewCategoryModal() {
    $('#addCategory')[0].reset();
    bootstrap.Modal.getOrCreateInstance(document.getElementById('createCategoryModal')).show();
}

function showEditCategoryModal(categoryId, categoryName, icon) {
    $('#updateCategoryInfoModalId').text('Category ID: ' + categoryId);
    $('#updateCategoryInfoModalName').text('Category Name: ' + categoryName);
    $('#updateCategoryInfoModalIcon').text('Icon: ' + (icon || 'Chưa có'));

    $('#categoryId_up').val(categoryId);
    $('#categoryName_up').val(categoryName);
    $('#icon_up').val('');

    bootstrap.Modal.getOrCreateInstance(document.getElementById('updateCategoryInfoModal')).show();
}

$(document).ready(function () {
    loadCategories('');

    $('#btnSearchCategory').on('click', function () {
        loadCategories($('#searchCategoryInput').val().trim());
    });

    $('#searchCategoryInput').on('keypress', function (e) {
        if (e.which === 13) {
            loadCategories($(this).val().trim());
        }
    });

    $(document).on('click', '.btn-edit-cate', function () {
        var btn = $(this);
        showEditCategoryModal(btn.data('id'), btn.data('name'), btn.data('icon'));
    });

    /* Add Category */
    $('form#addCategory').on('submit', function (e) {
        e.preventDefault();
        var formData = new FormData(this);

        $.ajax({
            url: contextPath + '/api/category/addCategory',
            type: 'POST',
            dataType: 'json',
            data: formData,
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('createCategoryModal')).hide();
                showAlert(res.message || 'Thêm Category thành công!', 'success');
                loadCategories($('#searchCategoryInput').val().trim());
            },
            error: function (xhr) {
                var msg = (xhr.responseJSON && xhr.responseJSON.message) ? xhr.responseJSON.message : 'Lỗi khi thêm Category!';
                showAlert(msg, 'danger');
            }
        });
    });

    /* Update Category */
    $('form#updateCategory').on('submit', function (e) {
        e.preventDefault();
        var formData = new FormData(this);

        $.ajax({
            url: contextPath + '/api/category/updateCategory',
            type: 'PUT',
            dataType: 'json',
            data: formData,
            cache: false,
            contentType: false,
            processData: false,
            success: function (res) {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('updateCategoryInfoModal')).hide();
                showAlert(res.message || 'Cập nhật Category thành công!', 'success');
                loadCategories($('#searchCategoryInput').val().trim());
            },
            error: function (xhr) {
                var msg = (xhr.responseJSON && xhr.responseJSON.message) ? xhr.responseJSON.message : 'Lỗi khi cập nhật Category!';
                showAlert(msg, 'danger');
            }
        });
    });

    /* Delete Category */
    $(document).on('click', '.btn-delete-cate', function () {
        var id = $(this).data('id');
        var row = $(this).closest('tr');
        if (confirm('Bạn có chắc chắn muốn xóa Category ID = ' + id + ' không?')) {
            $.ajax({
                type: 'DELETE',
                url: contextPath + '/api/category/deleteCategory?categoryId=' + id,
                dataType: 'json',
                success: function (res) {
                    row.fadeOut(300, function () {
                        $(this).remove();
                        loadCategories($('#searchCategoryInput').val().trim());
                    });
                    showAlert(res.message || 'Đã xóa Category!', 'success');
                },
                error: function (xhr) {
                    var msg = (xhr.responseJSON && xhr.responseJSON.message) ? xhr.responseJSON.message : 'Không thể xóa Category!';
                    showAlert(msg, 'danger');
                }
            });
        }
    });
});
