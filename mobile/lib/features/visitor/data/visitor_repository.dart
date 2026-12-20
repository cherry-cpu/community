import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class VisitorRepository {
  VisitorRepository({ApiClient? apiClient}) : _apiClient = apiClient ?? ApiClient();
  final ApiClient _apiClient;

  Future<String?> _restore() async {
    final preferences = await SharedPreferences.getInstance();
    _apiClient.accessToken = preferences.getString('access_token');
    _apiClient.tenantId = preferences.getString('tenant_id');
    return preferences.getString('user_role');
  }

  Future<String?> userRole() => _restore();

  Future<List<dynamic>> visitors({String? villaNumber}) async {
    await _restore();
    final q = villaNumber == null || villaNumber.trim().isEmpty
        ? ''
        : '?villaNumber=${Uri.encodeQueryComponent(villaNumber.trim())}';
    return _apiClient.getList('/visitors$q');
  }

  Future<List<dynamic>> parcels({String? villaNumber}) async {
    await _restore();
    final q = villaNumber == null || villaNumber.trim().isEmpty
        ? ''
        : '?villaNumber=${Uri.encodeQueryComponent(villaNumber.trim())}';
    return _apiClient.getList('/visitors/parcels$q');
  }

  Future<List<dynamic>> houses() async {
    await _restore();
    return _apiClient.getList('/visitors/houses');
  }

  Future<Map<String, dynamic>> createVisitor({
    required String visitorName,
    required DateTime validFrom,
    required DateTime validUntil,
    String? villaNumber,
    String? apartmentDetails,
  }) async {
    await _restore();
    return _apiClient.post('/visitors', body: {
      'visitorName': visitorName,
      'validFrom': validFrom.toUtc().toIso8601String(),
      'validUntil': validUntil.toUtc().toIso8601String(),
      if (villaNumber != null && villaNumber.trim().isNotEmpty)
        'villaNumber': villaNumber.trim(),
      if (apartmentDetails != null && apartmentDetails.trim().isNotEmpty)
        'apartmentDetails': apartmentDetails.trim(),
    });
  }

  Future<Map<String, dynamic>> watchmanRequest({
    required String visitorName,
    String? residentId,
    String? villaNumber,
    String? apartmentDetails,
  }) async {
    await _restore();
    return _apiClient.post('/visitors/watchman-request', body: {
      'visitorName': visitorName,
      if (residentId != null && residentId.isNotEmpty) 'residentId': residentId,
      if (villaNumber != null && villaNumber.trim().isNotEmpty)
        'villaNumber': villaNumber.trim(),
      if (apartmentDetails != null && apartmentDetails.trim().isNotEmpty)
        'apartmentDetails': apartmentDetails.trim(),
    });
  }

  Future<Map<String, dynamic>> approveVisitor(String id) async {
    await _restore();
    return _apiClient.put('/visitors/$id/approve', body: const {});
  }

  Future<Map<String, dynamic>> rejectVisitor(String id) async {
    await _restore();
    return _apiClient.put('/visitors/$id/reject', body: const {});
  }

  Future<Map<String, dynamic>> clearVisitor(String id) async {
    await _restore();
    return _apiClient.put('/visitors/$id/clear', body: const {});
  }

  Future<Map<String, dynamic>> createParcel({
    required String courierName,
    String? trackingReference,
    String? residentId,
    String? villaNumber,
  }) async {
    await _restore();
    return _apiClient.post('/visitors/parcels', body: {
      'courierName': courierName,
      if (trackingReference != null && trackingReference.trim().isNotEmpty)
        'trackingReference': trackingReference.trim(),
      if (residentId != null && residentId.isNotEmpty) 'residentId': residentId,
      if (villaNumber != null && villaNumber.trim().isNotEmpty) 'villaNumber': villaNumber.trim(),
    });
  }

  Future<Map<String, dynamic>> markParcelReady(String id) async {
    await _restore();
    return _apiClient.put('/visitors/parcels/$id/ready', body: const {});
  }

  Future<Map<String, dynamic>> collectParcel(String id) async {
    await _restore();
    return _apiClient.put('/visitors/parcels/$id/collect', body: const {});
  }
}
