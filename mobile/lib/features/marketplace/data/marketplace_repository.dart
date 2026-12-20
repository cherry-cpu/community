import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class MarketplaceRepository {
  MarketplaceRepository({ApiClient? apiClient}) : _api = apiClient ?? ApiClient();
  final ApiClient _api;

  Future<String?> _restore() async {
    final p = await SharedPreferences.getInstance();
    _api.accessToken = p.getString('access_token');
    _api.tenantId = p.getString('tenant_id');
    return p.getString('user_role');
  }

  Future<String?> userRole() => _restore();

  Future<List<dynamic>> listings([String? query]) async {
    await _restore();
    final suffix = query == null || query.isEmpty
        ? ''
        : '?query=${Uri.encodeQueryComponent(query)}';
    return _api.getList('/marketplace/listings$suffix');
  }

  Future<List<dynamic>> myListings() async {
    await _restore();
    return _api.getList('/marketplace/my-listings');
  }

  Future<List<dynamic>> pendingListings() async {
    await _restore();
    return _api.getList('/marketplace/pending');
  }

  Future<Map<String, dynamic>> createListing({
    required String title,
    required String description,
    required String category,
    required double price,
  }) async {
    await _restore();
    return _api.post(
      '/marketplace/listings',
      body: {
        'title': title,
        'description': description,
        'category': category,
        'price': price,
      },
    );
  }

  Future<Map<String, dynamic>> moderate(String id, String status) async {
    await _restore();
    return _api.put('/marketplace/listings/$id/moderate?status=$status', body: const {});
  }

  Future<void> wishlist(String id) async {
    await _restore();
    await _api.put('/marketplace/listings/$id/wishlist', body: const {});
  }

  Future<List<dynamic>> myVendors() async {
    await _restore();
    return _api.getList('/marketplace/vendors/mine');
  }

  Future<List<dynamic>> pendingVendors() async {
    await _restore();
    return _api.getList('/marketplace/vendors/pending');
  }

  Future<Map<String, dynamic>> createVendor({
    required String name,
    required String category,
    required String contact,
  }) async {
    await _restore();
    return _api.post('/marketplace/vendors', body: {
      'name': name,
      'category': category,
      'contact': contact,
    });
  }

  Future<Map<String, dynamic>> updateVendor({
    required String id,
    required String name,
    required String category,
    required String contact,
  }) async {
    await _restore();
    return _api.put('/marketplace/vendors/$id', body: {
      'name': name,
      'category': category,
      'contact': contact,
    });
  }

  Future<Map<String, dynamic>> approveVendor(String id) async {
    await _restore();
    return _api.put('/marketplace/vendors/$id/approve', body: const {});
  }

  Future<List<dynamic>> myServices() async {
    await _restore();
    return _api.getList('/service-directory/mine');
  }

  Future<List<dynamic>> pendingServices() async {
    await _restore();
    return _api.getList('/service-directory/pending');
  }

  Future<Map<String, dynamic>> createService({
    required String name,
    required String category,
    required String contact,
  }) async {
    await _restore();
    return _api.post('/service-directory', body: {
      'name': name,
      'category': category,
      'contact': contact,
    });
  }

  Future<Map<String, dynamic>> updateService({
    required String id,
    required String name,
    required String category,
    required String contact,
  }) async {
    await _restore();
    return _api.put('/service-directory/$id', body: {
      'name': name,
      'category': category,
      'contact': contact,
    });
  }

  Future<Map<String, dynamic>> approveService(String id) async {
    await _restore();
    return _api.post('/service-directory/$id/approve', body: const {});
  }
}
