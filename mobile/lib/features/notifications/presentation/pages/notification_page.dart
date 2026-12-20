import 'package:flutter/material.dart';

import '../../data/notification_repository.dart';

class NotificationPage extends StatefulWidget {
  const NotificationPage({super.key});

  @override
  State<NotificationPage> createState() => _NotificationPageState();
}

class _NotificationPageState extends State<NotificationPage> {
  final NotificationRepository _repository = NotificationRepository();
  late Future<List<dynamic>> _notices;
  late Future<List<dynamic>> _notifications;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() {
    _notices = _repository.notices();
    _notifications = _repository.notifications();
  }

  Future<void> _markRead(String id) async {
    try {
      await _repository.markRead(id);
      if (!mounted) return;
      setState(_reload);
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
      appBar: AppBar(title: const Text('Notices & Notifications')),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await Future.wait([_notices, _notifications]);
        },
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Text('Community notices', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 8),
            FutureBuilder<List<dynamic>>(
              future: _notices,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Padding(
                    padding: EdgeInsets.all(16),
                    child: Center(child: CircularProgressIndicator()),
                  );
                }
                if (snapshot.hasError) {
                  return ListTile(
                    leading: const Icon(Icons.error_outline),
                    title: const Text('Unable to load notices'),
                    subtitle: Text(snapshot.error.toString()),
                  );
                }
                final rows = snapshot.data ?? const [];
                if (rows.isEmpty) {
                  return const ListTile(title: Text('No published notices'));
                }
                return Column(
                  children: rows.map((row) {
                    final notice = row as Map<String, dynamic>;
                    return Card(
                      child: ListTile(
                        leading: const Icon(Icons.campaign_outlined),
                        title: Text(notice['title'] as String? ?? 'Notice'),
                        subtitle: Text(notice['message'] as String? ?? ''),
                        trailing: notice['category'] != null
                            ? Chip(label: Text(notice['category'].toString()))
                            : null,
                      ),
                    );
                  }).toList(),
                );
              },
            ),
            const SizedBox(height: 24),
            Text('Personal notifications', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 8),
            FutureBuilder<List<dynamic>>(
              future: _notifications,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Padding(
                    padding: EdgeInsets.all(16),
                    child: Center(child: CircularProgressIndicator()),
                  );
                }
                if (snapshot.hasError) {
                  return ListTile(
                    leading: const Icon(Icons.error_outline),
                    title: const Text('Unable to load notifications'),
                    subtitle: Text(snapshot.error.toString()),
                  );
                }
                final rows = snapshot.data ?? const [];
                if (rows.isEmpty) {
                  return const ListTile(
                    leading: Icon(Icons.notifications_none),
                    title: Text('No notifications yet'),
                  );
                }
                return Column(
                  children: rows.map((row) {
                    final item = row as Map<String, dynamic>;
                    final isRead = item['read'] as bool? ?? false;
                    final id = item['id'] as String?;
                    return Card(
                      child: ListTile(
                        leading: Icon(
                          isRead ? Icons.notifications_none : Icons.notifications_active,
                        ),
                        title: Text(item['title'] as String? ?? 'Notification'),
                        subtitle: Text(item['message'] as String? ?? ''),
                        trailing: !isRead && id != null
                            ? TextButton(
                                onPressed: () => _markRead(id),
                                child: const Text('Mark read'),
                              )
                            : const Text('Read'),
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
