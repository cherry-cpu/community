import 'package:shared_preferences/shared_preferences.dart';

import '../../../core/api/api_client.dart';

class ProfileRepository {
  ProfileRepository({ApiClient? apiClient})
      : _apiClient = apiClient ?? ApiClient();

  final ApiClient _apiClient;

  Future<String?> _restore() async {
    final prefs = await SharedPreferences.getInstance();
    _apiClient.accessToken = prefs.getString('access_token');
    _apiClient.tenantId = prefs.getString('tenant_id');
    return prefs.getString('community_name');
  }

  Future<String?> communityName() => _restore();

  Future<Map<String, dynamic>> getProfile() async {
    await _restore();
    return _apiClient.get('/community/profile');
  }

  Future<Map<String, dynamic>> updateProfile({
    required String fullName,
    String? phoneNumber,
  }) async {
    await _restore();
    return _apiClient.put(
      '/community/profile',
      body: {
        'fullName': fullName,
        'phoneNumber': phoneNumber ?? '',
      },
    );
  }

  Future<List<dynamic>> getFamilyMembers() async {
    await _restore();
    return _apiClient.getList('/community/profile/family-members');
  }

  Future<Map<String, dynamic>> addFamilyMember({
    required String fullName,
    required String relationship,
    String? phoneNumber,
  }) async {
    await _restore();
    return _apiClient.post(
      '/community/profile/family-members',
      body: {
        'fullName': fullName,
        'relationship': relationship,
        if (phoneNumber != null && phoneNumber.trim().isNotEmpty)
          'phoneNumber': phoneNumber.trim(),
      },
    );
  }

  Future<List<dynamic>> getVillas() async {
    await _restore();
    return _apiClient.getList('/community/villas');
  }
}

