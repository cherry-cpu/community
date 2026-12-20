import 'package:flutter/material.dart';
import '../../data/rewards_repository.dart';

class RewardsPage extends StatefulWidget {
  const RewardsPage({super.key});
  @override State<RewardsPage> createState() => _RewardsPageState();
}
class _RewardsPageState extends State<RewardsPage> {
  final _repo = RewardsRepository(); late Future<Map<String, dynamic>> _balance; late Future<List<dynamic>> _catalog;
  @override void initState() { super.initState(); _reload(); }
  void _reload() { _balance = _repo.balance(); _catalog = _repo.catalog(); }
  @override Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Rewards')),
    body: RefreshIndicator(onRefresh: () async { setState(_reload); await Future.wait([_balance, _catalog]); }, child: ListView(padding: const EdgeInsets.all(16), children: [
      FutureBuilder<Map<String, dynamic>>(future: _balance, builder: (_, s) => Card(child: ListTile(title: const Text('Available points'), subtitle: Text('${s.data?['balance'] ?? 0}')))),
      const SizedBox(height: 12), Text('Rewards catalog', style: Theme.of(context).textTheme.titleMedium),
      FutureBuilder<List<dynamic>>(future: _catalog, builder: (_, s) { if (!s.hasData) return const ListTile(title: Text('Loading rewards...')); final rows = s.data!; if (rows.isEmpty) return const ListTile(title: Text('No rewards available')); return Column(children: rows.map((row) { final item = row as Map<String, dynamic>; return ListTile(title: Text('${item['name'] ?? ''}'), subtitle: Text('${item['pointsCost'] ?? 0} points'), trailing: TextButton(onPressed: () async { await _repo.redeem(item['id'] as String); if (mounted) setState(_reload); }, child: const Text('Redeem'))); }).toList()); }),
    ])),
  );
}
