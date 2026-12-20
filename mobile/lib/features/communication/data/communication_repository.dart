import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class CommunicationRepository {
  CommunicationRepository({ApiClient? apiClient}) : _api = apiClient ?? ApiClient();
  final ApiClient _api;

  Future<String?> _restore() async {
    final prefs = await SharedPreferences.getInstance();
    _api.accessToken = prefs.getString('access_token');
    _api.tenantId = prefs.getString('tenant_id');
    return prefs.getString('user_role');
  }

  Future<String?> userRole() => _restore();

  Future<void> activateSos(String message) async {
    await _restore();
    await _api.post('/emergency/sos', body: {'message': message});
  }

  Future<List<dynamic>> sosAlerts() async {
    await _restore();
    return _api.getList('/emergency/sos');
  }

  Future<List<dynamic>> providers() async {
    await _restore();
    return _api.getList('/service-directory');
  }

  Future<List<dynamic>> rides() async {
    await _restore();
    return _api.getList('/car-pool/rides');
  }

  Future<Map<String, dynamic>> joinRide(String id) async {
    await _restore();
    return _api.post('/car-pool/rides/$id/join', body: <String, dynamic>{});
  }
}
