import 'package:flutter/material.dart';
import '../../data/bulk_purchase_repository.dart';

class BulkPurchasePage extends StatefulWidget {
  const BulkPurchasePage({super.key});

  @override
  State<BulkPurchasePage> createState() => _BulkPurchasePageState();
}

class _BulkPurchasePageState extends State<BulkPurchasePage> {
  final _repo = BulkPurchaseRepository();
  late Future<List<dynamic>> _items;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() => _items = _repo.list();

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Bulk buying')),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _showCreateDialog,
        icon: const Icon(Icons.add),
        label: const Text('New bulk buy'),
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await _items;
        },
        child: FutureBuilder<List<dynamic>>(
          future: _items,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return ListView(
                children: [
                  ListTile(
                    leading: const Icon(Icons.error_outline),
                    title: const Text('Unable to load purchases'),
                    subtitle: Text('${snapshot.error}'),
                  ),
                ],
              );
            }
            final rows = snapshot.data ?? <dynamic>[];
            if (rows.isEmpty) {
              return ListView(
                children: const [
                  ListTile(title: Text('No bulk purchases yet. Tap + to start one.')),
                ],
              );
            }
            return ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: rows.length,
              itemBuilder: (_, i) {
                final x = rows[i] as Map<String, dynamic>;
                final status = x['status'] as String? ?? 'OPEN';
                final deadlineRaw = x['deadline'] as String?;
                final deadlineDt = deadlineRaw != null ? DateTime.tryParse(deadlineRaw) : null;
                final isExpired = deadlineDt != null && !DateTime.now().toUtc().isBefore(deadlineDt);
                final canJoin = status == 'OPEN' && !isExpired;
                return Card(
                  child: ListTile(
                    title: Text(x['title'] as String? ?? 'Purchase'),
                    subtitle: Text(
                      '${x['category']} • Unit: ${x['unitPrice']}/${x['unitName']} (Market ${x['marketUnitPrice']})\n'
                      'Total: ${x['totalQuantity']} ${x['unitName']} • Saved ${x['savings']}'
                      '${deadlineDt != null ? ' • Ends ${deadlineDt.toLocal().toString().substring(0, 10)}' : ''}',
                    ),
                    isThreeLine: true,
                    trailing: canJoin
                        ? FilledButton.tonal(
                            onPressed: () => _participate(
                              x['id'] as String,
                              x['unitName'] as String? ?? 'units',
                            ),
                            child: const Text('Join'),
                          )
                        : Chip(label: Text(isExpired && status == 'OPEN' ? 'EXPIRED' : status)),
                    onTap: canJoin
                        ? () => _participate(x['id'] as String, x['unitName'] as String? ?? 'units')
                        : null,
                  ),
                );
              },
            );
          },
        ),
      ),
    );
  }

  Future<void> _showCreateDialog() async {
    const categories = ['FOOD', 'GROCERIES', 'HOME', 'ELECTRONICS', 'UTILITIES', 'SERVICES', 'OTHER'];
    final formKey = GlobalKey<FormState>();
    final title = TextEditingController();
    String selectedCategory = categories.first;
    final customCategory = TextEditingController();
    final unitPrice = TextEditingController();
    final marketPrice = TextEditingController();
    final unitName = TextEditingController(text: 'kg');
    final days = TextEditingController(text: '7');
    final vendor = TextEditingController();

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (dialogContext, setDialogState) => AlertDialog(
          title: const Text('Create bulk purchase'),
          content: SingleChildScrollView(
            child: Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  TextFormField(
                    controller: title,
                    decoration: const InputDecoration(labelText: 'Title'),
                    validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
                  ),
                  DropdownButtonFormField<String>(
                    initialValue: selectedCategory,
                    decoration: const InputDecoration(labelText: 'Category'),
                    items: categories
                        .map((c) => DropdownMenuItem<String>(value: c, child: Text(c)))
                        .toList(),
                    onChanged: (value) {
                      if (value != null) {
                        setDialogState(() => selectedCategory = value);
                      }
                    },
                  ),
                  if (selectedCategory == 'OTHER')
                    TextFormField(
                      controller: customCategory,
                      decoration: const InputDecoration(labelText: 'Custom category'),
                      validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
                    ),
                  TextFormField(
                    controller: unitPrice,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    decoration: const InputDecoration(labelText: 'Bulk unit price'),
                    validator: (v) {
                      final n = double.tryParse(v ?? '');
                      return n == null || n < 0.01 ? 'Enter price >= 0.01' : null;
                    },
                  ),
                  TextFormField(
                    controller: marketPrice,
                    keyboardType: const TextInputType.numberWithOptions(decimal: true),
                    decoration: const InputDecoration(labelText: 'Market unit price'),
                    validator: (v) {
                      final n = double.tryParse(v ?? '');
                      return n == null || n < 0.01 ? 'Enter price >= 0.01' : null;
                    },
                  ),
                  TextFormField(
                    controller: unitName,
                    decoration: const InputDecoration(labelText: 'Unit name (e.g. kg, piece)'),
                    validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
                  ),
                  TextFormField(
                    controller: days,
                    keyboardType: TextInputType.number,
                    decoration: const InputDecoration(labelText: 'Open for (days)'),
                    validator: (v) {
                      final n = int.tryParse(v ?? '');
                      return n == null || n < 1 ? 'Enter >= 1 day' : null;
                    },
                  ),
                  TextFormField(
                    controller: vendor,
                    decoration: const InputDecoration(labelText: 'Vendor details (optional)'),
                  ),
                ],
              ),
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(dialogContext),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () async {
                if (!formKey.currentState!.validate()) return;
                final finalCategory = selectedCategory == 'OTHER'
                    ? customCategory.text.trim().toUpperCase()
                    : selectedCategory;
                try {
                  await _repo.create(
                    title: title.text.trim(),
                    category: finalCategory,
                    unitPrice: double.parse(unitPrice.text.trim()),
                    marketUnitPrice: double.parse(marketPrice.text.trim()),
                    unitName: unitName.text.trim(),
                    deadline: DateTime.now().add(Duration(days: int.parse(days.text.trim()))),
                    vendorDetails: vendor.text.trim(),
                  );
                  if (!mounted || !dialogContext.mounted) return;
                  Navigator.pop(dialogContext);
                  setState(_reload);
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(content: Text('Bulk purchase created')),
                  );
                } catch (error) {
                  if (!mounted) return;
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text(error.toString())),
                  );
                }
              },
              child: const Text('Create'),
            ),
          ],
        ),
      ),
    );

    title.dispose();
    customCategory.dispose();
    unitPrice.dispose();
    marketPrice.dispose();
    unitName.dispose();
    days.dispose();
    vendor.dispose();
  }

  Future<void> _participate(String id, String unitName) async {
    final q = TextEditingController();
    final formKey = GlobalKey<FormState>();
    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Join bulk purchase'),
        content: Form(
          key: formKey,
          child: TextFormField(
            controller: q,
            keyboardType: const TextInputType.numberWithOptions(decimal: true),
            decoration: InputDecoration(labelText: 'Quantity ($unitName)'),
            validator: (v) {
              final value = double.tryParse(v ?? '');
              if (value == null || value < 0.001) {
                return 'Enter quantity >= 0.001';
              }
              return null;
            },
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () async {
              if (!formKey.currentState!.validate()) return;
              final value = double.parse(q.text.trim());
              try {
                await _repo.participate(id, value);
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                setState(_reload);
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Participation saved')),
                );
              } catch (error) {
                if (!mounted) return;
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text(error.toString())),
                );
              }
            },
            child: const Text('Confirm'),
          ),
        ],
      ),
    );
    q.dispose();
  }
}
