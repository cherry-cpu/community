import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class RewardsRepository {
  RewardsRepository({ApiClient? apiClient}) : _api = apiClient ?? ApiClient();
  final ApiClient _api;
  Future<void> _restore() async {
    final prefs = await SharedPreferences.getInstance();
    _api.accessToken = prefs.getString('access_token');
    _api.tenantId = prefs.getString('tenant_id');
  }
  Future<Map<String, dynamic>> balance() async { await _restore(); return _api.get('/rewards/balance'); }
  Future<List<dynamic>> catalog() async { await _restore(); return _api.getList('/rewards/catalog'); }
  Future<Map<String, dynamic>> redeem(String itemId) async { await _restore(); return _api.post('/rewards/redeem', body: {'catalogItemId': itemId, 'idempotencyKey': '${itemId}_${DateTime.now().millisecondsSinceEpoch}'}); }
}
