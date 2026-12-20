import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class ComplaintRepository {
  ComplaintRepository({ApiClient? apiClient}) : _apiClient = apiClient ?? ApiClient();
  final ApiClient _apiClient;

  Future<String?> _restore() async {
    final preferences = await SharedPreferences.getInstance();
    _apiClient.accessToken = preferences.getString('access_token');
    _apiClient.tenantId = preferences.getString('tenant_id');
    return preferences.getString('user_role');
  }

  Future<String?> userRole() => _restore();

  Future<List<dynamic>> list() async {
    await _restore();
    return _apiClient.getList('/complaints');
  }

  Future<Map<String, dynamic>> create({
    required String category,
    required String description,
  }) async {
    await _restore();
    return _apiClient.post('/complaints', body: {
      'category': category,
      'description': description,
    });
  }

  Future<Map<String, dynamic>> updateStatus(String id, String status) async {
    await _restore();
    return _apiClient.put('/complaints/$id', body: {'status': status});
  }
}
