import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import '../../../auth/presentation/bloc/auth_bloc.dart';
import '../../data/profile_repository.dart';

class ProfilePage extends StatefulWidget {
  const ProfilePage({super.key});

  @override
  State<ProfilePage> createState() => _ProfilePageState();
}

class _ProfilePageState extends State<ProfilePage> {
  final ProfileRepository _repository = ProfileRepository();
  late Future<({
    String? communityName,
    Map<String, dynamic> profile,
    List<dynamic> family,
    List<dynamic> villas,
  })> _dataFuture;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() {
    _dataFuture = _loadAll();
  }

  Future<({
    String? communityName,
    Map<String, dynamic> profile,
    List<dynamic> family,
    List<dynamic> villas,
  })> _loadAll() async {
    final communityName = await _repository.communityName();
    final results = await Future.wait([
      _repository.getProfile(),
      _repository.getFamilyMembers(),
      _repository.getVillas(),
    ]);
    return (
      communityName: communityName,
      profile: results[0] as Map<String, dynamic>,
      family: results[1] as List<dynamic>,
      villas: results[2] as List<dynamic>,
    );
  }

  Future<void> _showEditProfileDialog(Map<String, dynamic> profile) async {
    final nameController = TextEditingController(text: profile['fullName'] as String? ?? '');
    final phoneController = TextEditingController(text: profile['phoneNumber'] as String? ?? '');
    final saved = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Edit profile'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: nameController,
              decoration: const InputDecoration(labelText: 'Full Name'),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: phoneController,
              decoration: const InputDecoration(labelText: 'Mobile Number'),
              keyboardType: TextInputType.phone,
            ),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
        ],
      ),
    );
    if (saved == true && nameController.text.trim().isNotEmpty) {
      try {
        await _repository.updateProfile(
          fullName: nameController.text.trim(),
          phoneNumber: phoneController.text.trim(),
        );
        if (mounted) {
          setState(_reload);
        }
      } catch (error) {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
        }
      }
    }
    nameController.dispose();
    phoneController.dispose();
  }

  Future<void> _showAddFamilyDialog() async {
    final nameController = TextEditingController();
    final relationController = TextEditingController();
    final phoneController = TextEditingController();
    final saved = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Add family member'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: nameController,
              decoration: const InputDecoration(labelText: 'Full Name'),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: relationController,
              decoration: const InputDecoration(labelText: 'Relationship (e.g. SPOUSE, CHILD)'),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: phoneController,
              decoration: const InputDecoration(labelText: 'Mobile Number (optional)'),
              keyboardType: TextInputType.phone,
            ),
          ],
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Add')),
        ],
      ),
    );
    if (saved == true &&
        nameController.text.trim().isNotEmpty &&
        relationController.text.trim().isNotEmpty) {
      try {
        await _repository.addFamilyMember(
          fullName: nameController.text.trim(),
          relationship: relationController.text.trim(),
          phoneNumber: phoneController.text.trim(),
        );
        if (mounted) {
          setState(_reload);
        }
      } catch (error) {
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
        }
      }
    }
    nameController.dispose();
    relationController.dispose();
    phoneController.dispose();
  }

  String _resolveVillaLabel(String? villaId, List<dynamic> villas) {
    if (villaId == null) return 'Not assigned';
    for (final raw in villas) {
      final villa = raw as Map<String, dynamic>;
      if (villa['id'] == villaId) {
        return villa['villaNumber'] as String? ?? villaId;
      }
    }
    return villaId;
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('My profile')),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await _dataFuture;
        },
        child: FutureBuilder(
          future: _dataFuture,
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
                    title: const Text('Unable to load profile'),
                    subtitle: Text(snapshot.error.toString()),
                  ),
                  FilledButton.tonal(
                    onPressed: () {
                      context.read<AuthBloc>().add(const AuthLogoutRequested());
                      Navigator.of(context).popUntil((route) => route.isFirst);
                    },
                    child: const Text('Sign out'),
                  ),
                ],
              );
            }

            final data = snapshot.data!;
            final profile = data.profile;
            final villaLabel = _resolveVillaLabel(profile['villaId'] as String?, data.villas);

            return ListView(
              padding: const EdgeInsets.all(16),
              children: [
                const CircleAvatar(radius: 40, child: Icon(Icons.person, size: 40)),
                const SizedBox(height: 12),
                Text(
                  profile['fullName'] as String? ?? 'Resident',
                  textAlign: TextAlign.center,
                  style: Theme.of(context).textTheme.headlineSmall,
                ),
                Text(
                  '${profile['email'] ?? ''} • ${profile['role'] ?? ''}',
                  textAlign: TextAlign.center,
                ),
                const SizedBox(height: 16),
                Card(
                  child: Column(
                    children: [
                      if (data.communityName != null && data.communityName!.isNotEmpty)
                        ListTile(
                          leading: const Icon(Icons.apartment_outlined),
                          title: const Text('Community'),
                          subtitle: Text(data.communityName!),
                        ),
                      ListTile(
                        leading: const Icon(Icons.phone_outlined),
                        title: const Text('Mobile Number'),
                        subtitle: Text(profile['phoneNumber'] as String? ?? 'Not set'),
                        trailing: IconButton(
                          icon: const Icon(Icons.edit_outlined),
                          tooltip: 'Edit profile',
                          onPressed: () => _showEditProfileDialog(profile),
                        ),
                      ),
                      ListTile(
                        leading: const Icon(Icons.home_work_outlined),
                        title: const Text('Villa'),
                        subtitle: Text(villaLabel),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 16),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text('Family members', style: Theme.of(context).textTheme.titleMedium),
                    TextButton.icon(
                      onPressed: _showAddFamilyDialog,
                      icon: const Icon(Icons.person_add_outlined),
                      label: const Text('Add'),
                    ),
                  ],
                ),
                if (data.family.isEmpty)
                  const ListTile(title: Text('No family members added yet'))
                else
                  ...data.family.map((raw) {
                    final member = raw as Map<String, dynamic>;
                    return Card(
                      child: ListTile(
                        leading: const Icon(Icons.family_restroom),
                        title: Text(member['fullName'] as String? ?? ''),
                        subtitle: Text(
                          '${member['relationship'] ?? ''}${member['phoneNumber'] != null ? ' • ${member['phoneNumber']}' : ''}',
                        ),
                      ),
                    );
                  }),
                const SizedBox(height: 16),
                Text('Community villas', style: Theme.of(context).textTheme.titleMedium),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: data.villas.map((raw) {
                    final v = raw as Map<String, dynamic>;
                    return Chip(label: Text(v['villaNumber'] as String? ?? ''));
                  }).toList(),
                ),
                const SizedBox(height: 24),
                FilledButton.tonal(
                  onPressed: () {
                    context.read<AuthBloc>().add(const AuthLogoutRequested());
                    Navigator.of(context).popUntil((route) => route.isFirst);
                  },
                  child: const Text('Sign out'),
                ),
              ],
            );
          },
        ),
      ),
    );
  }
}
