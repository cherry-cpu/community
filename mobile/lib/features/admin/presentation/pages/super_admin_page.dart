import 'package:flutter/material.dart';
import '../../data/admin_repository.dart';

class SuperAdminPage extends StatefulWidget {
  const SuperAdminPage({super.key});

  @override
  State<SuperAdminPage> createState() => _SuperAdminPageState();
}

class _SuperAdminPageState extends State<SuperAdminPage> {
  final _repo = AdminRepository();
  String? _selectedCommunityId;
  late Future<Map<String, dynamic>> _overview;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() {
    _overview = _repo.superAdminOverview(communityId: _selectedCommunityId);
  }

  Future<void> _showCreateCommunityDialog() async {
    final formKey = GlobalKey<FormState>();
    final name = TextEditingController();
    final code = TextEditingController();
    final city = TextEditingController();
    final address = TextEditingController();

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Create community'),
        content: Form(
          key: formKey,
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextFormField(
                controller: name,
                decoration: const InputDecoration(labelText: 'Community Name'),
                validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
              ),
              TextFormField(
                controller: code,
                decoration: const InputDecoration(labelText: 'Short Code (optional)'),
              ),
              TextFormField(
                controller: city,
                decoration: const InputDecoration(labelText: 'City'),
              ),
              TextFormField(
                controller: address,
                decoration: const InputDecoration(labelText: 'Address'),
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
                await _repo.superAdminCreateCommunity(
                  name: name.text.trim(),
                  code: code.text.trim(),
                  city: city.text.trim(),
                  address: address.text.trim(),
                );
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                setState(_reload);
              } catch (error) {
                if (!mounted) return;
                ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
              }
            },
            child: const Text('Create'),
          ),
        ],
      ),
    );
    name.dispose();
    code.dispose();
    city.dispose();
    address.dispose();
  }

  Future<void> _showCreateAccountDialog(List<dynamic> communities) async {
    if (communities.isEmpty) return;
    final formKey = GlobalKey<FormState>();
    String communityId = _selectedCommunityId ?? (communities.first as Map<String, dynamic>)['id'] as String;
    String role = 'RESIDENT';
    final name = TextEditingController();
    final email = TextEditingController();
    final phone = TextEditingController();
    final password = TextEditingController();
    final villa = TextEditingController();

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (dialogContext, setDialogState) => AlertDialog(
          title: const Text('Super Admin: Create account'),
          content: SingleChildScrollView(
            child: Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  DropdownButtonFormField<String>(
                    initialValue: communityId,
                    decoration: const InputDecoration(labelText: 'Community'),
                    items: communities.map((c) {
                      final m = c as Map<String, dynamic>;
                      return DropdownMenuItem<String>(
                        value: m['id'] as String,
                        child: Text(m['name'] as String? ?? ''),
                      );
                    }).toList(),
                    onChanged: (v) {
                      if (v != null) setDialogState(() => communityId = v);
                    },
                  ),
                  DropdownButtonFormField<String>(
                    initialValue: role,
                    decoration: const InputDecoration(labelText: 'Role'),
                    items: const ['RESIDENT', 'SECURITY', 'VENDOR', 'COMMUNITY_ADMIN', 'SUPER_ADMIN']
                        .map((r) => DropdownMenuItem(value: r, child: Text(r)))
                        .toList(),
                    onChanged: (v) {
                      if (v != null) setDialogState(() => role = v);
                    },
                  ),
                  TextFormField(
                    controller: name,
                    decoration: const InputDecoration(labelText: 'Full Name'),
                    validator: (v) => v == null || v.trim().length < 2 ? 'Min 2 chars' : null,
                  ),
                  TextFormField(
                    controller: email,
                    decoration: const InputDecoration(labelText: 'Email'),
                    validator: (v) => v == null || !v.contains('@') ? 'Valid email required' : null,
                  ),
                  TextFormField(
                    controller: phone,
                    decoration: const InputDecoration(labelText: 'Mobile Number'),
                    validator: (v) => v == null || v.trim().length < 7 ? 'Valid mobile required' : null,
                  ),
                  TextFormField(
                    controller: villa,
                    decoration: const InputDecoration(labelText: 'Villa Number (optional)'),
                  ),
                  TextFormField(
                    controller: password,
                    decoration: const InputDecoration(labelText: 'Password (min 6 chars)'),
                    obscureText: true,
                    validator: (v) => v == null || v.trim().length < 6 ? 'Min 6 chars' : null,
                  ),
                ],
              ),
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(dialogContext), child: const Text('Cancel')),
            FilledButton(
              onPressed: () async {
                if (!formKey.currentState!.validate()) return;
                try {
                  await _repo.superAdminCreateAccount(
                    communityId: communityId,
                    fullName: name.text.trim(),
                    email: email.text.trim(),
                    phoneNumber: phone.text.trim(),
                    password: password.text,
                    role: role,
                    villaNumber: villa.text.trim(),
                  );
                  if (!mounted || !dialogContext.mounted) return;
                  Navigator.pop(dialogContext);
                  setState(_reload);
                } catch (error) {
                  if (!mounted) return;
                  ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
                }
              },
              child: const Text('Create account'),
            ),
          ],
        ),
      ),
    );
    name.dispose();
    email.dispose();
    phone.dispose();
    password.dispose();
    villa.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Super Admin Console'),
        actions: [
          IconButton(
            tooltip: 'New community',
            icon: const Icon(Icons.add_business_outlined),
            onPressed: _showCreateCommunityDialog,
          ),
        ],
      ),
      body: FutureBuilder<Map<String, dynamic>>(
        future: _overview,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (snapshot.hasError) {
            return ListView(
              padding: const EdgeInsets.all(16),
              children: [
                ListTile(
                  leading: const Icon(Icons.error_outline),
                  title: const Text('Unable to load Super Admin overview'),
                  subtitle: Text('${snapshot.error}'),
                ),
              ],
            );
          }

          final data = snapshot.data!;
          final communities = data['communities'] as List<dynamic>? ?? const [];
          final users = data['users'] as List<dynamic>? ?? const [];
          final bills = data['bills'] as List<dynamic>? ?? const [];
          final complaints = data['complaints'] as List<dynamic>? ?? const [];
          final bulk = data['bulkPurchases'] as List<dynamic>? ?? const [];

          return RefreshIndicator(
            onRefresh: () async {
              setState(_reload);
              await _overview;
            },
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                Row(
                  children: [
                    Expanded(
                      child: DropdownButtonFormField<String?>(
                        initialValue: _selectedCommunityId,
                        decoration: const InputDecoration(
                          labelText: 'Filter by community',
                          prefixIcon: Icon(Icons.filter_list),
                        ),
                        items: [
                          const DropdownMenuItem<String?>(
                            value: null,
                            child: Text('All communities'),
                          ),
                          ...communities.map((c) {
                            final m = c as Map<String, dynamic>;
                            return DropdownMenuItem<String?>(
                              value: m['id'] as String,
                              child: Text('${m['name']} (${m['code']})'),
                            );
                          }),
                        ],
                        onChanged: (value) {
                          setState(() {
                            _selectedCommunityId = value;
                            _reload();
                          });
                        },
                      ),
                    ),
                    const SizedBox(width: 12),
                    FilledButton.icon(
                      onPressed: () => _showCreateAccountDialog(communities),
                      icon: const Icon(Icons.person_add),
                      label: const Text('Create account'),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Text('Communities (${communities.length})', style: Theme.of(context).textTheme.titleLarge),
                ...communities.map((raw) {
                  final c = raw as Map<String, dynamic>;
                  final active = c['active'] as bool? ?? true;
                  return Card(
                    child: ListTile(
                      title: Text('${c['name']} (${c['code']})'),
                      subtitle: Text(
                        '${c['city'] ?? ''} • Users: ${c['userCount']} (Active: ${c['activeUserCount']}) • '
                        'Villas: ${c['villaCount']} • Open complaints: ${c['openComplaints']}\n'
                        'Dues: ₹${c['totalDues']} • Collected: ₹${c['totalCollected']}',
                      ),
                      isThreeLine: true,
                      trailing: TextButton(
                        onPressed: () async {
                          await _repo.superAdminSetCommunityStatus(c['id'] as String, !active);
                          if (mounted) setState(_reload);
                        },
                        child: Text(active ? 'Active' : 'Disabled'),
                      ),
                    ),
                  );
                }),
                const SizedBox(height: 16),
                Text('Accounts (${users.length})', style: Theme.of(context).textTheme.titleLarge),
                ...users.map((raw) {
                  final u = raw as Map<String, dynamic>;
                  return Card(
                    child: ListTile(
                      title: Text('${u['fullName']} • ${u['role']}'),
                      subtitle: Text(
                        '${u['communityName'] ?? ''} • ${u['email']} • ${u['phoneNumber'] ?? ''}'
                        '${u['villaNumber'] != null ? ' • House ${u['villaNumber']}' : ''}',
                      ),
                      trailing: Chip(label: Text((u['enabled'] as bool? ?? true) ? 'ACTIVE' : 'DISABLED')),
                    ),
                  );
                }),
                const SizedBox(height: 16),
                Text('Bills (${bills.length}) • Complaints (${complaints.length}) • Bulk (${bulk.length})',
                    style: Theme.of(context).textTheme.titleMedium),
                ...complaints.take(10).map((raw) {
                  final cmp = raw as Map<String, dynamic>;
                  return ListTile(
                    leading: const Icon(Icons.report_problem_outlined),
                    title: Text('${cmp['communityName']} • ${cmp['ticketNumber']} (${cmp['status']})'),
                    subtitle: Text('${cmp['category']}: ${cmp['description']}'),
                  );
                }),
              ],
            ),
          );
        },
      ),
    );
  }
}
