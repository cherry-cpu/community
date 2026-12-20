import 'package:flutter/material.dart';
import '../../data/communication_repository.dart';

class CommunicationPage extends StatefulWidget {
  const CommunicationPage({super.key});

  @override
  State<CommunicationPage> createState() => _CommunicationPageState();
}

class _CommunicationPageState extends State<CommunicationPage> {
  final _repo = CommunicationRepository();
  late Future<List<dynamic>> _providers;
  late Future<List<dynamic>> _rides;
  Future<List<dynamic>>? _sosAlerts;
  bool _isStaffOrSecurity = false;
  bool _isSecurityOnly = false;

  @override
  void initState() {
    super.initState();
    _reload();
    _loadRole();
  }

  Future<void> _loadRole() async {
    final role = await _repo.userRole();
    if (!mounted) return;
    final staff = role == 'SECURITY' || role == 'COMMUNITY_ADMIN' || role == 'SUPER_ADMIN';
    setState(() {
      _isStaffOrSecurity = staff;
      _isSecurityOnly = role == 'SECURITY';
      if (staff) {
        _sosAlerts = _repo.sosAlerts();
      }
    });
  }

  void _reload() {
    _providers = _repo.providers();
    _rides = _repo.rides();
    if (_isStaffOrSecurity) {
      _sosAlerts = _repo.sosAlerts();
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Help & safety')),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await Future.wait([
            _providers,
            if (!_isSecurityOnly) _rides,
            if (_sosAlerts != null) _sosAlerts!,
          ]);
        },
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            FilledButton.icon(
              style: FilledButton.styleFrom(backgroundColor: Colors.red),
              onPressed: () async {
                final messenger = ScaffoldMessenger.of(context);
                try {
                  await _repo.activateSos('Emergency assistance requested');
                  if (!mounted) return;
                  setState(_reload);
                  messenger.showSnackBar(
                    const SnackBar(content: Text('SOS sent to security')),
                  );
                } catch (error) {
                  if (!mounted) return;
                  messenger.showSnackBar(SnackBar(content: Text(error.toString())));
                }
              },
              icon: const Icon(Icons.emergency),
              label: const Text('Activate SOS'),
            ),
            if (_isStaffOrSecurity) ...[
              const SizedBox(height: 16),
              Text('Active SOS alerts', style: Theme.of(context).textTheme.titleMedium),
              FutureBuilder<List<dynamic>>(
                future: _sosAlerts,
                builder: (_, s) {
                  if (s.connectionState == ConnectionState.waiting) {
                    return const ListTile(title: Text('Loading SOS alerts...'));
                  }
                  if (s.hasError) {
                    return ListTile(title: Text('Error: ${s.error}'));
                  }
                  final rows = s.data ?? const [];
                  if (rows.isEmpty) {
                    return const ListTile(title: Text('No SOS alerts in this community'));
                  }
                  return Column(
                    children: rows.map((row) {
                      final sos = row as Map<String, dynamic>;
                      final villa = sos['villaNumber'] as String? ?? '';
                      return Card(
                        child: ListTile(
                          leading: const Icon(Icons.warning_amber, color: Colors.red),
                          title: Text(
                            '${sos['requesterName'] ?? 'Resident'}${villa.isNotEmpty ? ' (House $villa)' : ''}',
                          ),
                          subtitle: Text('${sos['message'] ?? ''}\n${sos['createdAt'] ?? ''}'),
                          isThreeLine: true,
                        ),
                      );
                    }).toList(),
                  );
                },
              ),
            ],
            const SizedBox(height: 16),
            Text('Approved service providers', style: Theme.of(context).textTheme.titleMedium),
            FutureBuilder<List<dynamic>>(
              future: _providers,
              builder: (_, s) {
                if (!s.hasData) return const ListTile(title: Text('Loading providers...'));
                final rows = s.data!;
                if (rows.isEmpty) return const ListTile(title: Text('No approved providers'));
                return Column(
                  children: rows.map((row) {
                    final p = row as Map<String, dynamic>;
                    return ListTile(
                      title: Text('${p['name'] ?? ''}'),
                      subtitle: Text('${p['category'] ?? ''} - ${p['contact'] ?? ''}'),
                    );
                  }).toList(),
                );
              },
            ),
            if (!_isSecurityOnly) ...[
              const SizedBox(height: 16),
              Text('Car-pool rides', style: Theme.of(context).textTheme.titleMedium),
              FutureBuilder<List<dynamic>>(
                future: _rides,
                builder: (_, s) {
                  if (!s.hasData) return const ListTile(title: Text('Loading rides...'));
                  final rows = s.data!;
                  if (rows.isEmpty) return const ListTile(title: Text('No open rides'));
                  return Column(
                    children: rows.map((row) {
                      final ride = row as Map<String, dynamic>;
                      return ListTile(
                        title: Text('${ride['origin'] ?? ''} to ${ride['destination'] ?? ''}'),
                        subtitle: Text('${ride['seatsAvailable'] ?? 0} seats available'),
                        trailing: TextButton(
                          onPressed: () async {
                            try {
                              await _repo.joinRide(ride['id'] as String);
                              if (mounted) setState(_reload);
                            } catch (error) {
                              if (mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  SnackBar(content: Text(error.toString())),
                                );
                              }
                            }
                          },
                          child: const Text('Join'),
                        ),
                      );
                    }).toList(),
                  );
                },
              ),
            ],
          ],
        ),
      ),
    );
  }
}
