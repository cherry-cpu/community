import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class AdminRepository {
  AdminRepository({ApiClient? apiClient}) : _api = apiClient ?? ApiClient();
  final ApiClient _api;

  Future<String?> _restore() async {
    final prefs = await SharedPreferences.getInstance();
    _api.accessToken = prefs.getString('access_token');
    _api.tenantId = prefs.getString('tenant_id');
    return prefs.getString('user_role');
  }

  Future<String?> userRole() => _restore();

  Future<List<dynamic>> listUsers() async {
    await _restore();
    return _api.getList('/admin/users');
  }

  Future<Map<String, dynamic>> createUser({
    required String fullName,
    required String email,
    required String phoneNumber,
    required String password,
    required String role,
    String? villaNumber,
  }) async {
    await _restore();
    return _api.post('/admin/users', body: {
      'fullName': fullName,
      'email': email,
      'phoneNumber': phoneNumber,
      'password': password,
      'role': role,
      if (villaNumber != null && villaNumber.trim().isNotEmpty)
        'villaNumber': villaNumber.trim(),
    });
  }

  Future<Map<String, dynamic>> updateUser({
    required String id,
    required String fullName,
    required String email,
    required String phoneNumber,
    required String role,
    String? password,
    String? villaNumber,
  }) async {
    await _restore();
    return _api.put('/admin/users/$id', body: {
      'fullName': fullName,
      'email': email,
      'phoneNumber': phoneNumber,
      'role': role,
      'villaNumber': villaNumber?.trim() ?? '',
      if (password != null && password.trim().isNotEmpty)
        'password': password.trim(),
    });
  }

  Future<Map<String, dynamic>> enableUser(String id) async {
    await _restore();
    return _api.put('/admin/users/$id/enable', body: const {});
  }

  Future<Map<String, dynamic>> disableUser(String id) async {
    await _restore();
    return _api.put('/admin/users/$id/disable', body: const {});
  }

  Future<Map<String, dynamic>> createVilla(String villaNumber) async {
    await _restore();
    return _api.post(
      '/admin/villas?villaNumber=${Uri.encodeQueryComponent(villaNumber.trim())}',
      body: const {},
    );
  }

  Future<Map<String, dynamic>> superAdminOverview({String? communityId}) async {
    await _restore();
    final q = communityId == null || communityId.isEmpty
        ? ''
        : '?communityId=${Uri.encodeQueryComponent(communityId)}';
    return _api.get('/super-admin/overview$q');
  }

  Future<Map<String, dynamic>> superAdminCreateCommunity({
    required String name,
    String? code,
    String? city,
    String? address,
  }) async {
    await _restore();
    return _api.post('/communities', body: {
      'name': name,
      if (code != null && code.trim().isNotEmpty) 'code': code.trim(),
      if (city != null && city.trim().isNotEmpty) 'city': city.trim(),
      if (address != null && address.trim().isNotEmpty) 'address': address.trim(),
    });
  }

  Future<Map<String, dynamic>> superAdminSetCommunityStatus(
    String id,
    bool active,
  ) async {
    await _restore();
    return _api.put('/communities/$id/status?active=$active', body: const {});
  }

  Future<Map<String, dynamic>> superAdminCreateAccount({
    required String communityId,
    required String fullName,
    required String email,
    required String phoneNumber,
    required String password,
    required String role,
    String? villaNumber,
  }) async {
    await _restore();
    return _api.post('/super-admin/users', body: {
      'communityId': communityId,
      'fullName': fullName,
      'email': email,
      'phoneNumber': phoneNumber,
      'password': password,
      'role': role,
      if (villaNumber != null && villaNumber.trim().isNotEmpty)
        'villaNumber': villaNumber.trim(),
    });
  }
}
