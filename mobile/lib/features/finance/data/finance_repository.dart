import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';

class FinanceRepository {
  FinanceRepository({ApiClient? apiClient}) : _apiClient = apiClient ?? ApiClient();
  final ApiClient _apiClient;

  Future<void> _restore() async {
    final preferences = await SharedPreferences.getInstance();
    _apiClient.accessToken = preferences.getString('access_token');
    _apiClient.tenantId = preferences.getString('tenant_id');
  }

  Future<List<dynamic>> bills() async {
    await _restore();
    return _apiClient.getList('/finance/bills');
  }

  Future<List<dynamic>> contributions() async {
    await _restore();
    return _apiClient.getList('/finance/contributions');
  }

  Future<List<dynamic>> payments() async {
    await _restore();
    return _apiClient.getList('/finance/payments');
  }

  Future<Map<String, dynamic>> pay({
    required double amount,
    required String payableType,
    required String payableId,
  }) async {
    await _restore();
    final idemKey = '$payableType-$payableId-${DateTime.now().microsecondsSinceEpoch}';
    final initiated = await _apiClient.post(
      '/finance/payments',
      body: {
        'amount': amount,
        'idempotencyKey': idemKey,
        'payableType': payableType,
        'payableId': payableId,
      },
    );
    final providerRef = initiated['providerReference'] as String? ?? '';
    if (providerRef.startsWith('MOCK-')) {
      return _apiClient.post(
        '/finance/payments/callback',
        body: {
          'transactionId': initiated['id'],
          'providerReference': providerRef,
          'amount': amount,
          'status': 'SUCCESS',
          'signature': 'mock-app-signature',
        },
      );
    }
    return initiated;
  }

  Future<Map<String, dynamic>> createContribution({
    required String title,
    required double amount,
  }) async {
    await _restore();
    return _apiClient.post(
      '/finance/contributions',
      body: {
        'title': title,
        'amount': amount,
      },
    );
  }
}
