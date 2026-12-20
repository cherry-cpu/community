import 'package:flutter/material.dart';
import '../../data/marketplace_repository.dart';

class VendorPortalPage extends StatefulWidget {
  const VendorPortalPage({super.key});

  @override
  State<VendorPortalPage> createState() => _VendorPortalPageState();
}

class _VendorPortalPageState extends State<VendorPortalPage> {
  final _repo = MarketplaceRepository();
  late Future<List<dynamic>> _vendors;
  late Future<List<dynamic>> _services;
  late Future<List<dynamic>> _listings;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() {
    _vendors = _repo.myVendors();
    _services = _repo.myServices();
    _listings = _repo.myListings();
  }

  Future<void> _showVendorDialog({Map<String, dynamic>? existing}) async {
    final formKey = GlobalKey<FormState>();
    final name = TextEditingController(text: existing?['name'] as String? ?? '');
    final category = TextEditingController(text: existing?['category'] as String? ?? 'FOOD');
    final contact = TextEditingController(text: existing?['contact'] as String? ?? '');
    final messenger = ScaffoldMessenger.of(context);

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(existing == null ? 'Create vendor profile' : 'Update vendor profile'),
        content: Form(
          key: formKey,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextFormField(
                controller: name,
                decoration: const InputDecoration(labelText: 'Business Name'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
              ),
              TextFormField(
                controller: category,
                decoration: const InputDecoration(labelText: 'Category'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
              ),
              TextFormField(
                controller: contact,
                decoration: const InputDecoration(labelText: 'Contact Info'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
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
                if (existing == null) {
                  await _repo.createVendor(
                    name: name.text.trim(),
                    category: category.text.trim(),
                    contact: contact.text.trim(),
                  );
                } else {
                  await _repo.updateVendor(
                    id: existing['id'] as String,
                    name: name.text.trim(),
                    category: category.text.trim(),
                    contact: contact.text.trim(),
                  );
                }
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                setState(_reload);
              } catch (error) {
                messenger.showSnackBar(SnackBar(content: Text(error.toString())));
              }
            },
            child: const Text('Save'),
          ),
        ],
      ),
    );
    name.dispose();
    category.dispose();
    contact.dispose();
  }

  Future<void> _showServiceDialog({Map<String, dynamic>? existing}) async {
    final formKey = GlobalKey<FormState>();
    final name = TextEditingController(text: existing?['name'] as String? ?? '');
    final category = TextEditingController(text: existing?['category'] as String? ?? 'PLUMBING');
    final contact = TextEditingController(text: existing?['contact'] as String? ?? '');
    final messenger = ScaffoldMessenger.of(context);

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(existing == null ? 'Add service offering' : 'Update service offering'),
        content: Form(
          key: formKey,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextFormField(
                controller: name,
                decoration: const InputDecoration(labelText: 'Service Name'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
              ),
              TextFormField(
                controller: category,
                decoration: const InputDecoration(labelText: 'Category'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
              ),
              TextFormField(
                controller: contact,
                decoration: const InputDecoration(labelText: 'Contact Info'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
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
                if (existing == null) {
                  await _repo.createService(
                    name: name.text.trim(),
                    category: category.text.trim(),
                    contact: contact.text.trim(),
                  );
                } else {
                  await _repo.updateService(
                    id: existing['id'] as String,
                    name: name.text.trim(),
                    category: category.text.trim(),
                    contact: contact.text.trim(),
                  );
                }
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                setState(_reload);
              } catch (error) {
                messenger.showSnackBar(SnackBar(content: Text(error.toString())));
              }
            },
            child: const Text('Save'),
          ),
        ],
      ),
    );
    name.dispose();
    category.dispose();
    contact.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Vendor portal')),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await Future.wait([_vendors, _services, _listings]);
        },
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text('My vendor profiles', style: Theme.of(context).textTheme.titleLarge),
                TextButton.icon(
                  onPressed: () => _showVendorDialog(),
                  icon: const Icon(Icons.add),
                  label: const Text('Add'),
                ),
              ],
            ),
            FutureBuilder<List<dynamic>>(
              future: _vendors,
              builder: (_, s) {
                if (s.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (s.hasError) return ListTile(title: Text('${s.error}'));
                final rows = s.data ?? const [];
                if (rows.isEmpty) return const ListTile(title: Text('No vendor profiles yet'));
                return Column(
                  children: rows.map((raw) {
                    final v = raw as Map<String, dynamic>;
                    final approved = v['approved'] as bool? ?? false;
                    return Card(
                      child: ListTile(
                        title: Text(v['name'] as String? ?? ''),
                        subtitle: Text('${v['category']} • ${v['contact']}'),
                        trailing: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Chip(label: Text(approved ? 'APPROVED' : 'PENDING')),
                            IconButton(
                              icon: const Icon(Icons.edit_outlined),
                              onPressed: () => _showVendorDialog(existing: v),
                            ),
                          ],
                        ),
                      ),
                    );
                  }).toList(),
                );
              },
            ),
            const SizedBox(height: 16),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text('My service offerings', style: Theme.of(context).textTheme.titleLarge),
                TextButton.icon(
                  onPressed: () => _showServiceDialog(),
                  icon: const Icon(Icons.add),
                  label: const Text('Add'),
                ),
              ],
            ),
            FutureBuilder<List<dynamic>>(
              future: _services,
              builder: (_, s) {
                if (s.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (s.hasError) return ListTile(title: Text('${s.error}'));
                final rows = s.data ?? const [];
                if (rows.isEmpty) return const ListTile(title: Text('No service offerings yet'));
                return Column(
                  children: rows.map((raw) {
                    final sp = raw as Map<String, dynamic>;
                    final approved = sp['approved'] as bool? ?? false;
                    return Card(
                      child: ListTile(
                        title: Text(sp['name'] as String? ?? ''),
                        subtitle: Text('${sp['category']} • ${sp['contact']} • Rating ${sp['rating'] ?? 0}'),
                        trailing: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Chip(label: Text(approved ? 'APPROVED' : 'PENDING')),
                            IconButton(
                              icon: const Icon(Icons.edit_outlined),
                              onPressed: () => _showServiceDialog(existing: sp),
                            ),
                          ],
                        ),
                      ),
                    );
                  }).toList(),
                );
              },
            ),
            const SizedBox(height: 16),
            Text('My marketplace listings', style: Theme.of(context).textTheme.titleLarge),
            FutureBuilder<List<dynamic>>(
              future: _listings,
              builder: (_, s) {
                if (s.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (s.hasError) return ListTile(title: Text('${s.error}'));
                final rows = s.data ?? const [];
                if (rows.isEmpty) return const ListTile(title: Text('No listings yet'));
                return Column(
                  children: rows.map((raw) {
                    final l = raw as Map<String, dynamic>;
                    return Card(
                      child: ListTile(
                        title: Text(l['title'] as String? ?? ''),
                        subtitle: Text('${l['category']} • ₹${l['price']}'),
                        trailing: Chip(label: Text('${l['status'] ?? 'PENDING_REVIEW'}')),
                      ),
                    );
                  }).toList(),
                );
              },
            ),
          ],
        ),
      ),
    );
  }
}
