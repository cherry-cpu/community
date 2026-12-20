import 'package:flutter/material.dart';
import '../../data/visitor_repository.dart';

class VisitorPage extends StatefulWidget {
  const VisitorPage({super.key});

  @override
  State<VisitorPage> createState() => _VisitorPageState();
}

class _VisitorPageState extends State<VisitorPage> {
  final VisitorRepository _repository = VisitorRepository();
  final _villaFilter = TextEditingController();
  late Future<List<dynamic>> _visitors;
  late Future<List<dynamic>> _parcels;
  bool _isStaffOrSecurity = false;
  bool _isSecurityOnly = false;
  List<dynamic> _houses = const [];

  @override
  void initState() {
    super.initState();
    _reload();
    _loadRole();
  }

  Future<void> _loadRole() async {
    final role = await _repository.userRole();
    final staff = role == 'SECURITY' || role == 'COMMUNITY_ADMIN' || role == 'SUPER_ADMIN';
    List<dynamic> houses = const [];
    if (staff) {
      try {
        houses = await _repository.houses();
      } catch (_) {}
    }
    if (!mounted) return;
    setState(() {
      _isStaffOrSecurity = staff;
      _isSecurityOnly = role == 'SECURITY';
      _houses = houses;
    });
  }

  void _reload() {
    final filter = _villaFilter.text.trim();
    _visitors = _repository.visitors(villaNumber: filter);
    _parcels = _repository.parcels(villaNumber: filter);
  }

  @override
  void dispose() {
    _villaFilter.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Visitors and parcels')),
      floatingActionButton: _isStaffOrSecurity
          ? Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                FloatingActionButton.extended(
                  heroTag: 'parcel-fab',
                  onPressed: () => _showCreateParcel(context),
                  icon: const Icon(Icons.inventory_2_outlined),
                  label: const Text('Log parcel'),
                ),
                const SizedBox(height: 10),
                FloatingActionButton.extended(
                  heroTag: 'visitor-fab',
                  onPressed: () => _showCreateVisitor(context),
                  icon: const Icon(Icons.person_add_alt_1),
                  label: const Text('Log visitor'),
                ),
              ],
            )
          : FloatingActionButton(
              onPressed: () => _showCreateVisitor(context),
              child: const Icon(Icons.add),
            ),
      body: RefreshIndicator(
        onRefresh: () async {
          setState(_reload);
          await Future.wait([_visitors, _parcels]);
        },
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            if (_isStaffOrSecurity) ...[
              TextField(
                controller: _villaFilter,
                decoration: InputDecoration(
                  labelText: 'Filter by house / villa number (e.g. A-101)',
                  suffixIcon: IconButton(
                    icon: const Icon(Icons.search),
                    onPressed: () => setState(_reload),
                  ),
                ),
                onSubmitted: (_) => setState(_reload),
              ),
              const SizedBox(height: 16),
            ],
            _section('Visitor passes', _visitors, (item) {
              final status = item['status'] as String? ?? 'PENDING';
              final villa = item['villaNumber'] as String?;
              final apt = item['apartmentDetails'] as String?;
              final resident = item['residentName'] as String?;
              final houseTag = [
                if (villa != null && villa.isNotEmpty) 'Villa/Apt $villa',
                if (apt != null && apt.isNotEmpty) apt,
                if (resident != null && resident.isNotEmpty) 'Owner: $resident',
              ].join(' • ');
              return Card(
                child: ListTile(
                  leading: const Icon(Icons.qr_code),
                  title: Text(item['visitorName'] as String? ?? 'Visitor'),
                  subtitle: Text(
                    '${houseTag.isNotEmpty ? '$houseTag\n' : ''}${item['validFrom']} - ${item['validUntil']}',
                  ),
                  isThreeLine: houseTag.isNotEmpty,
                  trailing: _visitorTrailing(item['id'] as String, status),
                ),
              );
            }),
            _section('Parcels', _parcels, (item) {
              final status = item['status'] as String? ?? 'RECEIVED';
              final villa = item['villaNumber'] as String?;
              final resident = item['residentName'] as String?;
              final houseTag = [
                if (villa != null && villa.isNotEmpty) 'House $villa',
                if (resident != null && resident.isNotEmpty) resident,
              ].join(' • ');
              return Card(
                child: ListTile(
                  leading: const Icon(Icons.inventory_2_outlined),
                  title: Text(item['courierName'] as String? ?? 'Parcel'),
                  subtitle: Text(
                    '${houseTag.isNotEmpty ? '$houseTag\n' : ''}${item['trackingReference'] ?? 'No tracking reference'}',
                  ),
                  isThreeLine: houseTag.isNotEmpty,
                  trailing: _parcelTrailing(item['id'] as String, status),
                ),
              );
            }),
          ],
        ),
      ),
    );
  }

  Widget _visitorTrailing(String id, String status) {
    if (status == 'PENDING') {
      if (_isSecurityOnly) {
        return const Chip(label: Text('Awaiting Owner'));
      }
      return Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          TextButton(
            onPressed: () => _runAction(() => _repository.approveVisitor(id), 'Visitor confirmed'),
            child: const Text('Confirm'),
          ),
          TextButton(
            onPressed: () => _runAction(() => _repository.rejectVisitor(id), 'Visitor rejected'),
            child: const Text('Reject'),
          ),
        ],
      );
    }
    if (_isStaffOrSecurity && (status == 'APPROVED' || status == 'USED')) {
      return TextButton(
        onPressed: () => _runAction(() => _repository.clearVisitor(id), 'Visitor allowed / cleared'),
        child: const Text('Allow / Clear'),
      );
    }
    return Chip(label: Text(status));
  }

  Widget _parcelTrailing(String id, String status) {
    if (_isStaffOrSecurity && status == 'RECEIVED') {
      return TextButton(
        onPressed: () => _runAction(() => _repository.markParcelReady(id), 'Parcel marked ready'),
        child: const Text('Mark ready'),
      );
    }
    if (status == 'RECEIVED' || status == 'READY_FOR_COLLECTION') {
      return TextButton(
        onPressed: () => _runAction(() => _repository.collectParcel(id), 'Parcel collected'),
        child: const Text('Collect'),
      );
    }
    return Chip(label: Text(status));
  }

  Future<void> _runAction(Future<dynamic> Function() fn, String successMessage) async {
    try {
      await fn();
      if (!mounted) return;
      setState(_reload);
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(successMessage)));
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(error.toString())));
      }
    }
  }

  Widget _section(
    String title,
    Future<List<dynamic>> data,
    Widget Function(Map<String, dynamic>) tile,
  ) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(title, style: Theme.of(context).textTheme.titleLarge),
        FutureBuilder<List<dynamic>>(
          future: data,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return ListTile(
                leading: const Icon(Icons.error_outline),
                title: const Text('Unable to load visitor data'),
                subtitle: Text(snapshot.error.toString()),
              );
            }
            final rows = snapshot.data ?? <dynamic>[];
            if (rows.isEmpty) return const ListTile(title: Text('No records found'));
            return Column(children: rows.map((row) => tile(row as Map<String, dynamic>)).toList());
          },
        ),
        const SizedBox(height: 16),
      ],
    );
  }

  Future<void> _showCreateVisitor(BuildContext context) async {
    final name = TextEditingController();
    final villaController = TextEditingController();
    final apartmentDetails = TextEditingController();
    String? selectedResidentId;
    final formKey = GlobalKey<FormState>();

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (dialogContext, setDialogState) => AlertDialog(
          title: Text(_isStaffOrSecurity ? 'Log community visitor' : 'Create visitor pass'),
          content: SingleChildScrollView(
            child: Form(
              key: formKey,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  TextFormField(
                    controller: name,
                    decoration: const InputDecoration(labelText: 'Visitor name'),
                    validator: (value) => value == null || value.trim().isEmpty ? 'Enter a name' : null,
                  ),
                  const SizedBox(height: 10),
                  if (_isStaffOrSecurity && _houses.isNotEmpty)
                    DropdownButtonFormField<String>(
                      initialValue: selectedResidentId,
                      decoration: const InputDecoration(labelText: 'House / Owner'),
                      items: _houses.map((h) {
                        final row = h as Map<String, dynamic>;
                        final villa = row['villaNumber'] as String? ?? '';
                        final fullName = row['fullName'] as String? ?? '';
                        return DropdownMenuItem<String>(
                          value: row['residentId'] as String,
                          child: Text(villa.isNotEmpty ? '$villa - $fullName' : fullName),
                        );
                      }).toList(),
                      onChanged: (v) => setDialogState(() => selectedResidentId = v),
                    ),
                  TextFormField(
                    controller: villaController,
                    decoration: const InputDecoration(
                      labelText: 'Villa / Apartment Number (e.g. A-101)',
                    ),
                    validator: (value) {
                      if ((selectedResidentId == null || selectedResidentId!.isEmpty) &&
                          (value == null || value.trim().isEmpty) &&
                          apartmentDetails.text.trim().isEmpty) {
                        return 'Provide Villa/Apartment details';
                      }
                      return null;
                    },
                  ),
                  TextFormField(
                    controller: apartmentDetails,
                    decoration: const InputDecoration(
                      labelText: 'Apartment / Block / Floor details',
                    ),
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
                  if (_isStaffOrSecurity) {
                    await _repository.watchmanRequest(
                      visitorName: name.text.trim(),
                      residentId: selectedResidentId,
                      villaNumber: villaController.text.trim(),
                      apartmentDetails: apartmentDetails.text.trim(),
                    );
                  } else {
                    await _repository.createVisitor(
                      visitorName: name.text.trim(),
                      validFrom: DateTime.now(),
                      validUntil: DateTime.now().add(const Duration(hours: 24)),
                      villaNumber: villaController.text.trim(),
                      apartmentDetails: apartmentDetails.text.trim(),
                    );
                  }
                  if (!mounted || !dialogContext.mounted) return;
                  Navigator.pop(dialogContext);
                  setState(_reload);
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(content: Text('Visitor pass created; owner notified for confirmation')),
                  );
                } catch (error) {
                  if (!mounted) return;
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text(error.toString())),
                  );
                }
              },
              child: const Text('Create'),
            ),
          ],
        ),
      ),
    );
    name.dispose();
    villaController.dispose();
    apartmentDetails.dispose();
  }

  Future<void> _showCreateParcel(BuildContext context) async {
    final courier = TextEditingController();
    final tracking = TextEditingController();
    final villaController = TextEditingController();
    String? selectedResidentId;
    final formKey = GlobalKey<FormState>();

    await showDialog<void>(
      context: context,
      builder: (dialogContext) => StatefulBuilder(
        builder: (dialogContext, setDialogState) => AlertDialog(
          title: const Text('Log house parcel'),
          content: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextFormField(
                  controller: courier,
                  decoration: const InputDecoration(labelText: 'Courier name (e.g. Amazon)'),
                  validator: (v) => v == null || v.trim().isEmpty ? 'Required' : null,
                ),
                TextFormField(
                  controller: tracking,
                  decoration: const InputDecoration(labelText: 'Tracking reference (optional)'),
                ),
                if (_houses.isNotEmpty)
                  DropdownButtonFormField<String>(
                    initialValue: selectedResidentId,
                    decoration: const InputDecoration(labelText: 'House / Resident'),
                    items: _houses.map((h) {
                      final row = h as Map<String, dynamic>;
                      final villa = row['villaNumber'] as String? ?? '';
                      final fullName = row['fullName'] as String? ?? '';
                      return DropdownMenuItem<String>(
                        value: row['residentId'] as String,
                        child: Text(villa.isNotEmpty ? '$villa - $fullName' : fullName),
                      );
                    }).toList(),
                    onChanged: (v) => setDialogState(() => selectedResidentId = v),
                  ),
                TextFormField(
                  controller: villaController,
                  decoration: const InputDecoration(
                    labelText: 'Or Villa / House Number (e.g. A-101)',
                  ),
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
                  await _repository.createParcel(
                    courierName: courier.text.trim(),
                    trackingReference: tracking.text.trim(),
                    residentId: selectedResidentId,
                    villaNumber: villaController.text.trim(),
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
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );
    courier.dispose();
    tracking.dispose();
    villaController.dispose();
  }
}
