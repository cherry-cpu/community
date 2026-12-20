import 'package:flutter/material.dart';
import '../../data/complaint_repository.dart';

class ComplaintPage extends StatefulWidget {
  const ComplaintPage({super.key});

  @override
  State<ComplaintPage> createState() => _ComplaintPageState();
}

class _ComplaintPageState extends State<ComplaintPage> {
  final ComplaintRepository _repository = ComplaintRepository();
  late Future<List<dynamic>> _complaints;
  bool _canManageStatus = false;

  @override
  void initState() {
    super.initState();
    _reload();
    _loadRole();
  }

  Future<void> _loadRole() async {
    final role = await _repository.userRole();
    if (!mounted) return;
    setState(() {
      _canManageStatus = role == 'SECURITY' || role == 'COMMUNITY_ADMIN' || role == 'SUPER_ADMIN';
    });
  }

  void _reload() => _complaints = _repository.list();

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Complaints')),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _showCreate(context),
        child: const Icon(Icons.add),
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await _complaints;
        },
        child: FutureBuilder<List<dynamic>>(
          future: _complaints,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return ListView(
                children: [
                  ListTile(
                    leading: const Icon(Icons.error_outline),
                    title: const Text('Unable to load complaints'),
                    subtitle: Text(snapshot.error.toString()),
                  ),
                ],
              );
            }
            final items = snapshot.data ?? <dynamic>[];
            if (items.isEmpty) {
              return ListView(
                children: const [
                  ListTile(
                    leading: Icon(Icons.report_problem_outlined),
                    title: Text('No complaints yet'),
                    subtitle: Text('Raise a service issue and track its SLA.'),
                  ),
                ],
              );
            }
            return ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: items.length,
              itemBuilder: (_, index) {
                final item = items[index] as Map<String, dynamic>;
                final status = item['status'] as String? ?? 'OPEN';
                final nextStatuses = _nextStatuses(status);
                return Card(
                  child: ListTile(
                    leading: const Icon(Icons.report_problem_outlined),
                    title: Text('${item['ticketNumber'] ?? 'Complaint'} • ${item['category'] as String? ?? 'Issue'}'),
                    subtitle: Text('${item['description']}\nSLA: ${item['slaDueAt']}'),
                    isThreeLine: true,
                    trailing: _canManageStatus && nextStatuses.isNotEmpty
                        ? PopupMenuButton<String>(
                            onSelected: (next) => _updateStatus(item['id'] as String, next),
                            itemBuilder: (_) => nextStatuses
                                .map((s) => PopupMenuItem(value: s, child: Text('Mark $s')))
                                .toList(),
                            child: Chip(label: Text(status)),
                          )
                        : Chip(label: Text(status)),
                  ),
                );
              },
            );
          },
        ),
      ),
    );
  }

  List<String> _nextStatuses(String status) {
    switch (status) {
      case 'OPEN':
        return const ['ASSIGNED', 'IN_PROGRESS'];
      case 'ASSIGNED':
        return const ['IN_PROGRESS', 'OPEN'];
      case 'IN_PROGRESS':
        return const ['RESOLVED'];
      case 'RESOLVED':
        return const ['CLOSED'];
      default:
        return const [];
    }
  }

  Future<void> _updateStatus(String id, String status) async {
    try {
      await _repository.updateStatus(id, status);
      if (mounted) setState(_reload);
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
      }
    }
  }

  Future<void> _showCreate(BuildContext context) async {
    final category = TextEditingController();
    final description = TextEditingController();
    final formKey = GlobalKey<FormState>();
    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Raise complaint'),
        content: Form(
          key: formKey,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextFormField(
                controller: category,
                decoration: const InputDecoration(labelText: 'Category'),
                validator: (value) => value == null || value.trim().isEmpty ? 'Enter a category' : null,
              ),
              TextFormField(
                controller: description,
                decoration: const InputDecoration(labelText: 'Description'),
                maxLines: 4,
                validator: (value) => value == null || value.trim().isEmpty ? 'Enter a description' : null,
              ),
            ],
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(dialogContext), child: const Text('Cancel')),
          FilledButton(
            onPressed: () async {
              if (!formKey.currentState!.validate()) return;
              try {
                await _repository.create(
                  category: category.text.trim(),
                  description: description.text.trim(),
                );
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                setState(_reload);
              } catch (error) {
                if (!mounted) return;
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text(error.toString())),
                );
              }
            },
            child: const Text('Submit'),
          ),
        ],
      ),
    );
    category.dispose();
    description.dispose();
  }
}
