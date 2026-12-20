import 'package:shared_preferences/shared_preferences.dart';

import '../../../core/api/api_client.dart';

class NotificationRepository {
  NotificationRepository({ApiClient? apiClient})
      : _apiClient = apiClient ?? ApiClient();

  final ApiClient _apiClient;

  Future<void> _restore() async {
    final prefs = await SharedPreferences.getInstance();
    _apiClient.accessToken = prefs.getString('access_token');
    _apiClient.tenantId = prefs.getString('tenant_id');
  }

  Future<List<dynamic>> notices() async {
    await _restore();
    return _apiClient.getList('/notifications/notices');
  }

  Future<List<dynamic>> notifications() async {
    await _restore();
    return _apiClient.getList('/notifications');
  }

  Future<Map<String, dynamic>> markRead(String notificationId) async {
    await _restore();
    return _apiClient.put('/notifications/$notificationId/read', body: const {});
  }
}

