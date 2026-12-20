import 'package:flutter/material.dart';
import '../../data/poll_repository.dart';

class PollPage extends StatefulWidget {
  const PollPage({super.key});

  @override
  State<PollPage> createState() => _PollPageState();
}

class _PollPageState extends State<PollPage> {
  final _repo = PollRepository();
  late Future<List<dynamic>> _polls;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() => _polls = _repo.list();

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('Polls and surveys')),
        body: RefreshIndicator(
          onRefresh: () async {
            setState(_reload);
            await _polls;
          },
          child: FutureBuilder<List<dynamic>>(
            future: _polls,
            builder: (context, s) {
              if (s.connectionState == ConnectionState.waiting) {
                return const Center(child: CircularProgressIndicator());
              }
              if (s.hasError) {
                return ListView(
                  children: [
                    ListTile(
                      title: const Text('Unable to load polls'),
                      subtitle: Text('${s.error}'),
                    ),
                  ],
                );
              }
              final rows = s.data ?? <dynamic>[];
              if (rows.isEmpty) {
                return ListView(
                  children: const [
                    ListTile(title: Text('No polls available')),
                  ],
                );
              }
              return ListView.builder(
                padding: const EdgeInsets.all(12),
                itemCount: rows.length,
                itemBuilder: (_, i) {
                  final p = rows[i] as Map<String, dynamic>;
                  final opts = (p['options'] as List<dynamic>? ?? <dynamic>[]);
                  return Card(
                    child: ExpansionTile(
                      title: Text(p['question'] as String? ?? 'Poll'),
                      subtitle: Text(p['status'] as String? ?? 'OPEN'),
                      children: opts.map((o) {
                        final x = o as Map<String, dynamic>;
                        return ListTile(
                          title: Text(x['label'] as String? ?? ''),
                          trailing: Text('${x['votes'] ?? 0} votes'),
                          onTap: () async {
                            if ((p['status'] as String?) != 'OPEN') return;
                            await _repo.vote(
                              p['id'] as String,
                              x['id'] as String,
                            );
                            setState(_reload);
                          },
                        );
                      }).toList(),
                    ),
                  );
                },
              );
            },
          ),
        ),
      );
}

