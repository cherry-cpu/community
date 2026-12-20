import 'package:shared_preferences/shared_preferences.dart';

import '../../../core/api/api_client.dart';

class CommunitySummary {
  const CommunitySummary({
    required this.id,
    required this.name,
    required this.code,
    this.city,
  });

  final String id;
  final String name;
  final String code;
  final String? city;

  factory CommunitySummary.fromJson(Map<String, dynamic> json) {
    return CommunitySummary(
      id: json['id'] as String,
      name: json['name'] as String,
      code: json['code'] as String? ?? '',
      city: json['city'] as String?,
    );
  }
}

class AuthSession {
  const AuthSession({
    required this.accessToken,
    required this.tenantId,
    this.communityName,
    this.role,
    this.fullName,
    this.userId,
  });

  final String accessToken;
  final String tenantId;
  final String? communityName;
  final String? role;
  final String? fullName;
  final String? userId;
}

class AuthRepository {
  AuthRepository({ApiClient? apiClient}) : _apiClient = apiClient ?? ApiClient();

  final ApiClient _apiClient;

  Future<List<CommunitySummary>> fetchCommunities() async {
    final rows = await _apiClient.getList('/communities');
    return rows
        .map((row) => CommunitySummary.fromJson(row as Map<String, dynamic>))
        .toList();
  }

  Future<AuthSession?> restoreSession() async {
    final preferences = await SharedPreferences.getInstance();
    final accessToken = preferences.getString('access_token');
    final tenantId = preferences.getString('tenant_id');
    if (accessToken == null || tenantId == null) {
      return null;
    }
    _apiClient.accessToken = accessToken;
    _apiClient.tenantId = tenantId;
    return AuthSession(
      accessToken: accessToken,
      tenantId: tenantId,
      communityName: preferences.getString('community_name'),
      role: preferences.getString('user_role'),
      fullName: preferences.getString('user_full_name'),
      userId: preferences.getString('user_id'),
    );
  }

  Future<AuthSession> login({
    required String identifier,
    required String password,
    required String tenantId,
    String? communityName,
  }) async {
    _apiClient.accessToken = null;
    _apiClient.tenantId = tenantId;
    final response = await _apiClient.post(
      '/auth/login',
      body: {
        'identifier': identifier,
        'password': password,
      },
    );
    return _persistSession(response, fallbackTenantId: tenantId, communityName: communityName);
  }

  Future<AuthSession> _persistSession(
    Map<String, dynamic> response, {
    required String fallbackTenantId,
    String? communityName,
  }) async {
    final resolvedTenantId = response['tenantId'] as String? ?? fallbackTenantId;
    final resolvedCommunityName = response['communityName'] as String? ?? communityName;
    final role = response['role'] as String?;
    final fullName = response['fullName'] as String?;
    final userId = response['userId'] as String?;
    final session = AuthSession(
      accessToken: response['accessToken'] as String,
      tenantId: resolvedTenantId,
      communityName: resolvedCommunityName,
      role: role,
      fullName: fullName,
      userId: userId,
    );
    _apiClient.accessToken = session.accessToken;
    _apiClient.tenantId = session.tenantId;
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString('access_token', session.accessToken);
    await preferences.setString('tenant_id', session.tenantId);
    if (resolvedCommunityName != null && resolvedCommunityName.trim().isNotEmpty) {
      await preferences.setString('community_name', resolvedCommunityName.trim());
    }
    if (role != null) {
      await preferences.setString('user_role', role);
    }
    if (fullName != null) {
      await preferences.setString('user_full_name', fullName);
    }
    if (userId != null) {
      await preferences.setString('user_id', userId);
    }
    return session;
  }

  Future<void> logout() async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.remove('access_token');
    await preferences.remove('tenant_id');
    await preferences.remove('community_name');
    await preferences.remove('user_role');
    await preferences.remove('user_full_name');
    await preferences.remove('user_id');
    _apiClient.accessToken = null;
    _apiClient.tenantId = null;
  }
}
