import 'package:flutter/material.dart';
import '../../data/admin_repository.dart';

class AdminUsersPage extends StatefulWidget {
  const AdminUsersPage({super.key});

  @override
  State<AdminUsersPage> createState() => _AdminUsersPageState();
}

class _AdminUsersPageState extends State<AdminUsersPage> {
  final _repo = AdminRepository();
  late Future<List<dynamic>> _users;
  bool _isSuperAdmin = false;

  @override
  void initState() {
    super.initState();
    _reload();
    _loadRole();
  }

  Future<void> _loadRole() async {
    final role = await _repo.userRole();
    if (!mounted) return;
    setState(() => _isSuperAdmin = role == 'SUPER_ADMIN');
  }

  void _reload() {
    _users = _repo.listUsers();
  }

  String? _validateEmail(String? value) {
    final v = value?.trim() ?? '';
    if (v.isEmpty) return 'Email is required';
    final emailRegex = RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$');
    if (!emailRegex.hasMatch(v)) return 'Enter a valid email address';
    return null;
  }

  String? _validatePhone(String? value) {
    final v = (value ?? '').replaceAll(RegExp(r'[\s\-()]'), '');
    if (v.isEmpty) return 'Mobile number is required';
    if (!RegExp(r'^\+?[0-9]{7,20}$').hasMatch(v)) {
      return 'Enter 7-20 digits';
    }
    return null;
  }

  Future<void> _toggleEnabled(Map<String, dynamic> user) async {
    final id = user['id'] as String;
    final currentlyEnabled = user['enabled'] as bool? ?? true;
    try {
      if (currentlyEnabled) {
        await _repo.disableUser(id);
      } else {
        await _repo.enableUser(id);
      }
      if (!mounted) return;
      setState(_reload);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(currentlyEnabled ? 'Person disabled' : 'Person enabled')),
      );
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
    }
  }

  Future<void> _showAddVillaDialog() async {
    final villaController = TextEditingController();
    final formKey = GlobalKey<FormState>();
    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Add villa / house'),
        content: Form(
          key: formKey,
          child: TextFormField(
            controller: villaController,
            decoration: const InputDecoration(labelText: 'Villa / House number (e.g. C-301)'),
            validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(dialogContext), child: const Text('Cancel')),
          FilledButton(
            onPressed: () async {
              if (!formKey.currentState!.validate()) return;
              try {
                await _repo.createVilla(villaController.text.trim());
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Villa added')),
                );
              } catch (error) {
                if (!mounted) return;
                ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
              }
            },
            child: const Text('Add'),
          ),
        ],
      ),
    );
    villaController.dispose();
  }

  Future<void> _showPersonDialog({Map<String, dynamic>? existing}) async {
    final isEdit = existing != null;
    final formKey = GlobalKey<FormState>();
    final name = TextEditingController(text: existing?['fullName'] as String? ?? '');
    final email = TextEditingController(text: existing?['email'] as String? ?? '');
    final phone = TextEditingController(text: existing?['phoneNumber'] as String? ?? '');
    final villa = TextEditingController(text: existing?['villaNumber'] as String? ?? '');
    final password = TextEditingController();
    final roles = _isSuperAdmin
        ? const ['RESIDENT', 'SECURITY', 'VENDOR', 'COMMUNITY_ADMIN', 'TENANT', 'SUPER_ADMIN']
        : const ['RESIDENT', 'SECURITY', 'VENDOR', 'COMMUNITY_ADMIN', 'TENANT'];
    String role = existing?['role'] as String? ?? 'RESIDENT';
    if (!roles.contains(role)) role = 'RESIDENT';

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (dialogContext, setDialogState) => AlertDialog(
          title: Text(isEdit ? 'Update community person' : 'Add community person'),
          content: SingleChildScrollView(
            child: Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  TextFormField(
                    controller: name,
                    decoration: const InputDecoration(labelText: 'Full Name'),
                    validator: (v) =>
                        v == null || v.trim().length < 2 ? 'Enter at least 2 characters' : null,
                  ),
                  TextFormField(
                    controller: email,
                    decoration: const InputDecoration(labelText: 'Email'),
                    keyboardType: TextInputType.emailAddress,
                    validator: _validateEmail,
                  ),
                  TextFormField(
                    controller: phone,
                    decoration: const InputDecoration(labelText: 'Mobile Number'),
                    keyboardType: TextInputType.phone,
                    validator: _validatePhone,
                  ),
                  TextFormField(
                    controller: villa,
                    decoration: const InputDecoration(labelText: 'Villa / House Number (optional)'),
                  ),
                  DropdownButtonFormField<String>(
                    initialValue: role,
                    decoration: const InputDecoration(labelText: 'Role'),
                    items: roles
                        .map((r) => DropdownMenuItem(value: r, child: Text(r)))
                        .toList(),
                    onChanged: (v) {
                      if (v != null) setDialogState(() => role = v);
                    },
                  ),
                  TextFormField(
                    controller: password,
                    decoration: InputDecoration(
                      labelText: isEdit ? 'New Password (optional)' : 'Password (min 6 chars)',
                    ),
                    obscureText: true,
                    validator: (v) {
                      if (!isEdit && (v == null || v.trim().length < 6)) {
                        return 'Password must be at least 6 characters';
                      }
                      if (isEdit && v != null && v.trim().isNotEmpty && v.trim().length < 6) {
                        return 'Password must be at least 6 characters';
                      }
                      return null;
                    },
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
                  if (isEdit) {
                    await _repo.updateUser(
                      id: existing['id'] as String,
                      fullName: name.text.trim(),
                      email: email.text.trim(),
                      phoneNumber: phone.text.trim(),
                      role: role,
                      password: password.text,
                      villaNumber: villa.text.trim(),
                    );
                  } else {
                    await _repo.createUser(
                      fullName: name.text.trim(),
                      email: email.text.trim(),
                      phoneNumber: phone.text.trim(),
                      password: password.text,
                      role: role,
                      villaNumber: villa.text.trim(),
                    );
                  }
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
              child: Text(isEdit ? 'Save' : 'Create'),
            ),
          ],
        ),
      ),
    );

    name.dispose();
    email.dispose();
    phone.dispose();
    villa.dispose();
    password.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Community people'),
        actions: [
          IconButton(
            tooltip: 'Add villa',
            icon: const Icon(Icons.home_work_outlined),
            onPressed: _showAddVillaDialog,
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => _showPersonDialog(),
        icon: const Icon(Icons.person_add),
        label: const Text('Add person'),
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await _users;
        },
        child: FutureBuilder<List<dynamic>>(
          future: _users,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return ListView(
                children: [
                  ListTile(
                    leading: const Icon(Icons.error_outline),
                    title: const Text('Unable to load community people'),
                    subtitle: Text('${snapshot.error}'),
                  ),
                ],
              );
            }
            final rows = snapshot.data ?? const [];
            if (rows.isEmpty) {
              return ListView(children: const [ListTile(title: Text('No users found'))]);
            }
            return ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: rows.length,
              itemBuilder: (_, index) {
                final u = rows[index] as Map<String, dynamic>;
                final enabled = u['enabled'] as bool? ?? true;
                final villa = u['villaNumber'] as String?;
                return Card(
                  child: ListTile(
                    leading: Icon(
                      enabled ? Icons.person : Icons.person_off_outlined,
                      color: enabled ? null : Colors.grey,
                    ),
                    title: Text('${u['fullName']} (${u['role']})'),
                    subtitle: Text(
                      '${u['email']} • ${u['phoneNumber'] ?? 'No phone'}'
                      '${villa != null && villa.isNotEmpty ? ' • House $villa' : ''}',
                    ),
                    trailing: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        IconButton(
                          tooltip: 'Edit',
                          icon: const Icon(Icons.edit_outlined),
                          onPressed: () => _showPersonDialog(existing: u),
                        ),
                        TextButton(
                          onPressed: () => _toggleEnabled(u),
                          child: Text(enabled ? 'Disable' : 'Enable'),
                        ),
                      ],
                    ),
                  ),
                );
              },
            );
          },
        ),
      ),
    );
  }
}
