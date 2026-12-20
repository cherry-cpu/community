import 'package:flutter/material.dart';
import '../../data/finance_repository.dart';

class FinancePage extends StatefulWidget {
  const FinancePage({super.key});

  @override
  State<FinancePage> createState() => _FinancePageState();
}

class _FinancePageState extends State<FinancePage> {
  final FinanceRepository _repository = FinanceRepository();
  late Future<List<dynamic>> _bills;
  late Future<List<dynamic>> _contributions;
  late Future<List<dynamic>> _payments;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() {
    _bills = _repository.bills();
    _contributions = _repository.contributions();
    _payments = _repository.payments();
  }

  Future<void> _payItem({
    required String title,
    required double amount,
    required String payableType,
    required String payableId,
  }) async {
    try {
      final result = await _repository.pay(
        amount: amount,
        payableType: payableType,
        payableId: payableId,
      );
      if (!mounted) return;
      setState(_reload);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            'Paid "$title" (${result['status']})${result['receiptNumber'] != null ? ' • Receipt ${result['receiptNumber']}' : ''}',
          ),
        ),
      );
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error.toString())),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Payments and bills')),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await Future.wait([_bills, _contributions, _payments]);
        },
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            _section('Maintenance bills', _bills, (item) {
              final status = (item['status'] as String? ?? 'PENDING').toUpperCase();
              final isPaid = status == 'SUCCESS' || status == 'PAID';
              final amount = (item['amount'] as num).toDouble();
              return Card(
                child: ListTile(
                  leading: const Icon(Icons.receipt_long),
                  title: Text(item['billingPeriod'] as String? ?? 'Maintenance bill'),
                  subtitle: Text('Amount: ₹$amount • Due: ${item['dueDate']}'),
                  trailing: isPaid
                      ? Chip(label: Text(status))
                      : FilledButton(
                          onPressed: () => _payItem(
                            title: item['billingPeriod'] as String? ?? 'Maintenance bill',
                            amount: amount,
                            payableType: 'BILL',
                            payableId: item['id'] as String,
                          ),
                          child: const Text('Pay now'),
                        ),
                ),
              );
            }),
            _section('Contributions', _contributions, (item) {
              final status = (item['status'] as String? ?? 'PENDING').toUpperCase();
              final isPaid = status == 'SUCCESS' || status == 'PAID';
              final amount = (item['amount'] as num).toDouble();
              return Card(
                child: ListTile(
                  leading: const Icon(Icons.payments_outlined),
                  title: Text(item['title'] as String? ?? 'Contribution'),
                  subtitle: Text('₹$amount • $status'),
                  trailing: isPaid
                      ? Chip(label: Text(status))
                      : FilledButton(
                          onPressed: () => _payItem(
                            title: item['title'] as String? ?? 'Contribution',
                            amount: amount,
                            payableType: 'CONTRIBUTION',
                            payableId: item['id'] as String,
                          ),
                          child: const Text('Pay now'),
                        ),
                ),
              );
            }),
            _section('Payment history', _payments, (item) {
              return Card(
                child: ListTile(
                  leading: const Icon(Icons.verified_outlined),
                  title: Text('₹${item['amount']} • ${item['status']}'),
                  subtitle: Text(
                    item['receiptNumber'] != null
                        ? 'Receipt: ${item['receiptNumber']}'
                        : 'Ref: ${item['providerReference'] ?? ''}',
                  ),
                ),
              );
            }),
          ],
        ),
      ),
    );
  }

  Widget _section(
    String title,
    Future<List<dynamic>> data,
    Widget Function(Map<String, dynamic>) tile,
  ) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(title, style: Theme.of(context).textTheme.titleLarge),
        FutureBuilder<List<dynamic>>(
          future: data,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Padding(
                padding: EdgeInsets.all(16),
                child: Center(child: CircularProgressIndicator()),
              );
            }
            if (snapshot.hasError) {
              return ListTile(
                leading: const Icon(Icons.error_outline),
                title: const Text('Unable to load finance data'),
                subtitle: Text(snapshot.error.toString()),
              );
            }
            final rows = snapshot.data ?? <dynamic>[];
            if (rows.isEmpty) return const ListTile(title: Text('No records found'));
            return Column(children: rows.map((row) => tile(row as Map<String, dynamic>)).toList());
          },
        ),
        const SizedBox(height: 16),
      ],
    );
  }
}
