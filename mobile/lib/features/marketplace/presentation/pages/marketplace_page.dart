import 'package:flutter/material.dart';
import '../../data/marketplace_repository.dart';

class MarketplacePage extends StatefulWidget {
  const MarketplacePage({super.key});

  @override
  State<MarketplacePage> createState() => _MarketplacePageState();
}

class _MarketplacePageState extends State<MarketplacePage> {
  final _repo = MarketplaceRepository();
  final _search = TextEditingController();
  late Future<List<dynamic>> _published;
  late Future<List<dynamic>> _mine;
  Future<List<dynamic>>? _pending;
  bool _isAdmin = false;

  @override
  void initState() {
    super.initState();
    _reload();
    _loadRole();
  }

  Future<void> _loadRole() async {
    final role = await _repo.userRole();
    if (!mounted) return;
    final admin = role == 'COMMUNITY_ADMIN' || role == 'SUPER_ADMIN';
    setState(() {
      _isAdmin = admin;
      if (admin) {
        _pending = _repo.pendingListings();
      }
    });
  }

  void _reload() {
    _published = _repo.listings(_search.text);
    _mine = _repo.myListings();
    if (_isAdmin) {
      _pending = _repo.pendingListings();
    }
  }

  @override
  void dispose() {
    _search.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return DefaultTabController(
      length: _isAdmin ? 3 : 2,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('Marketplace'),
          bottom: TabBar(
            tabs: [
              const Tab(text: 'Browse'),
              const Tab(text: 'My listings'),
              if (_isAdmin) const Tab(text: 'Approvals'),
            ],
          ),
        ),
        floatingActionButton: FloatingActionButton.extended(
          onPressed: _showCreateListingDialog,
          icon: const Icon(Icons.add),
          label: const Text('Add listing'),
        ),
        body: TabBarView(
          children: [
            Column(
              children: [
                Padding(
                  padding: const EdgeInsets.all(12),
                  child: TextField(
                    controller: _search,
                    decoration: InputDecoration(
                      labelText: 'Search listings',
                      suffixIcon: IconButton(
                        icon: const Icon(Icons.search),
                        onPressed: () => setState(_reload),
                      ),
                    ),
                    onSubmitted: (_) => setState(_reload),
                  ),
                ),
                Expanded(
                  child: _listingList(
                    _published,
                    emptyText: 'No published listings',
                    builder: (x) => Card(
                      child: ListTile(
                        title: Text(x['title'] as String? ?? 'Listing'),
                        subtitle: Text('${x['category']} • ₹${x['price']}\n${x['description'] ?? ''}'),
                        isThreeLine: true,
                        trailing: IconButton(
                          icon: const Icon(Icons.favorite_border),
                          onPressed: () async {
                            final messenger = ScaffoldMessenger.of(context);
                            try {
                              await _repo.wishlist(x['id'] as String);
                              if (!mounted) return;
                              messenger.showSnackBar(
                                const SnackBar(content: Text('Added to wishlist')),
                              );
                            } catch (error) {
                              if (!mounted) return;
                              messenger.showSnackBar(
                                SnackBar(content: Text(error.toString())),
                              );
                            }
                          },
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
            _listingList(
              _mine,
              emptyText: 'You have not posted any listings yet.',
              builder: (x) => Card(
                child: ListTile(
                  title: Text(x['title'] as String? ?? 'Listing'),
                  subtitle: Text('${x['category']} • ₹${x['price']}\n${x['description'] ?? ''}'),
                  isThreeLine: true,
                  trailing: Chip(label: Text('${x['status'] ?? 'PENDING_REVIEW'}')),
                ),
              ),
            ),
            if (_isAdmin)
              _listingList(
                _pending ?? Future.value(const []),
                emptyText: 'No listings awaiting moderation',
                builder: (x) => Card(
                  child: ListTile(
                    title: Text(x['title'] as String? ?? 'Listing'),
                    subtitle: Text('${x['category']} • ₹${x['price']}\n${x['description'] ?? ''}'),
                    isThreeLine: true,
                    trailing: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        IconButton(
                          icon: const Icon(Icons.check_circle_outline, color: Colors.green),
                          tooltip: 'Publish',
                          onPressed: () => _moderate(x['id'] as String, 'PUBLISHED'),
                        ),
                        IconButton(
                          icon: const Icon(Icons.cancel_outlined, color: Colors.red),
                          tooltip: 'Reject',
                          onPressed: () => _moderate(x['id'] as String, 'REJECTED'),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }

  Widget _listingList(
    Future<List<dynamic>> future, {
    required String emptyText,
    required Widget Function(Map<String, dynamic>) builder,
  }) {
    return RefreshIndicator(
      onRefresh: () async {
        setState(_reload);
        await future;
      },
      child: FutureBuilder<List<dynamic>>(
        future: future,
        builder: (context, s) {
          if (s.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (s.hasError) {
            return ListView(
              children: [
                ListTile(
                  title: const Text('Unable to load marketplace'),
                  subtitle: Text('${s.error}'),
                ),
              ],
            );
          }
          final rows = s.data ?? <dynamic>[];
          if (rows.isEmpty) {
            return ListView(children: [ListTile(title: Text(emptyText))]);
          }
          return ListView.builder(
            padding: const EdgeInsets.all(12),
            itemCount: rows.length,
            itemBuilder: (_, i) => builder(rows[i] as Map<String, dynamic>),
          );
        },
      ),
    );
  }

  Future<void> _moderate(String id, String status) async {
    try {
      await _repo.moderate(id, status);
      if (mounted) setState(_reload);
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
      }
    }
  }

  Future<void> _showCreateListingDialog() async {
    final formKey = GlobalKey<FormState>();
    final title = TextEditingController();
    final description = TextEditingController();
    final category = TextEditingController(text: 'FURNITURE');
    final price = TextEditingController();

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Post marketplace listing'),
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
                TextFormField(
                  controller: category,
                  decoration: const InputDecoration(labelText: 'Category'),
                  validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
                ),
                TextFormField(
                  controller: price,
                  keyboardType: const TextInputType.numberWithOptions(decimal: true),
                  decoration: const InputDecoration(labelText: 'Price'),
                  validator: (v) {
                    final n = double.tryParse(v ?? '');
                    return n == null || n < 0.01 ? 'Enter price >= 0.01' : null;
                  },
                ),
                TextFormField(
                  controller: description,
                  maxLines: 3,
                  decoration: const InputDecoration(labelText: 'Description'),
                  validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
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
                await _repo.createListing(
                  title: title.text.trim(),
                  description: description.text.trim(),
                  category: category.text.trim(),
                  price: double.parse(price.text.trim()),
                );
                if (!mounted || !dialogContext.mounted) return;
                Navigator.pop(dialogContext);
                setState(_reload);
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Listing submitted for review (see My listings)')),
                );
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

    title.dispose();
    description.dispose();
    category.dispose();
    price.dispose();
  }
}
