import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class BulkPurchaseRepository {
  BulkPurchaseRepository({ApiClient? apiClient}) : _apiClient = apiClient ?? ApiClient();
  final ApiClient _apiClient;

  Future<void> _restore() async {
    final p = await SharedPreferences.getInstance();
    _apiClient.accessToken = p.getString('access_token');
    _apiClient.tenantId = p.getString('tenant_id');
  }

  Future<List<dynamic>> list() async {
    await _restore();
    return _apiClient.getList('/bulk-purchases');
  }

  Future<Map<String, dynamic>> create({
    required String title,
    required String category,
    required double unitPrice,
    required double marketUnitPrice,
    required String unitName,
    required DateTime deadline,
    String? vendorDetails,
  }) async {
    await _restore();
    return _apiClient.post(
      '/bulk-purchases',
      body: {
        'title': title,
        'category': category,
        'unitPrice': unitPrice,
        'marketUnitPrice': marketUnitPrice,
        'unitName': unitName,
        'deadline': deadline.toUtc().toIso8601String(),
        if (vendorDetails != null && vendorDetails.trim().isNotEmpty)
          'vendorDetails': vendorDetails.trim(),
      },
    );
  }

  Future<Map<String, dynamic>> participate(String id, double quantity) async {
    await _restore();
    return _apiClient.put(
      '/bulk-purchases/$id/participation',
      body: {'quantity': quantity},
    );
  }
}
