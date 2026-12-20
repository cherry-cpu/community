import 'package:flutter/material.dart';
import '../../data/event_repository.dart';

class EventPage extends StatefulWidget {
  const EventPage({super.key});

  @override
  State<EventPage> createState() => _EventPageState();
}

class _EventPageState extends State<EventPage> {
  final _repo = EventRepository();
  late Future<List<dynamic>> _events;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() => _events = _repo.list();

  Future<void> _participate(String eventId, String action) async {
    try {
      if (action == 'attendance') {
        await _repo.attend(eventId);
      } else {
        await _repo.volunteer(eventId);
      }
      if (!mounted) return;
      setState(_reload);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Registered as ${action == 'attendance' ? 'attendee' : 'volunteer'}')),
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
      appBar: AppBar(title: const Text('Community events')),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await _events;
        },
        child: FutureBuilder<List<dynamic>>(
          future: _events,
          builder: (context, s) {
            if (s.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (s.hasError) {
              return ListView(
                children: [
                  ListTile(
                    title: const Text('Unable to load events'),
                    subtitle: Text('${s.error}'),
                  ),
                ],
              );
            }
            final rows = s.data ?? <dynamic>[];
            if (rows.isEmpty) {
              return ListView(
                children: const [
                  ListTile(title: Text('No events published')),
                ],
              );
            }
            return ListView.builder(
              padding: const EdgeInsets.all(12),
              itemCount: rows.length,
              itemBuilder: (_, i) {
                final e = rows[i] as Map<String, dynamic>;
                final participants = e['participants'] as List<dynamic>? ?? const [];
                final attendees = e['attendeeCount'] ?? 0;
                final volunteers = e['volunteerCount'] ?? 0;
                return Card(
                  child: ExpansionTile(
                    title: Text(e['title'] as String? ?? 'Event'),
                    subtitle: Text(
                      '${e['description']}\n'
                      'Budget ₹${e['budget']} • Collected ₹${e['collected']} • '
                      'Attendees: $attendees • Volunteers: $volunteers',
                    ),
                    trailing: PopupMenuButton<String>(
                      onSelected: (v) => _participate(e['id'] as String, v),
                      itemBuilder: (_) => const [
                        PopupMenuItem(value: 'attendance', child: Text('Attend')),
                        PopupMenuItem(value: 'volunteer', child: Text('Volunteer')),
                      ],
                    ),
                    children: [
                      if (participants.isEmpty)
                        const ListTile(title: Text('No participants yet'))
                      else
                        ...participants.map((raw) {
                          final p = raw as Map<String, dynamic>;
                          final villa = p['villaNumber'] as String? ?? '';
                          return ListTile(
                            dense: true,
                            leading: Icon(
                              p['type'] == 'VOLUNTEER'
                                  ? Icons.volunteer_activism_outlined
                                  : Icons.person_outline,
                            ),
                            title: Text(p['fullName'] as String? ?? 'Resident'),
                            subtitle: villa.isNotEmpty ? Text('House $villa') : null,
                            trailing: Chip(label: Text('${p['type'] ?? 'ATTENDANCE'}')),
                          );
                        }),
                    ],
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
