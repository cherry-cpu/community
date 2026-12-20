import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import '../../data/auth_repository.dart';
import '../bloc/auth_bloc.dart';

class LoginPage extends StatefulWidget {
  const LoginPage({super.key});

  @override
  State<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final _formKey = GlobalKey<FormState>();
  final _communityController = TextEditingController();
  final _identifierController = TextEditingController();
  final _passwordController = TextEditingController();

  List<CommunitySummary> _communities = const [];
  CommunitySummary? _selectedCommunity;

  @override
  void initState() {
    super.initState();
    _communityController.text = 'Greenwood Villas';
    _loadCommunities();
  }

  Future<void> _loadCommunities() async {
    try {
      final items = await context.read<AuthBloc>().loadCommunities();
      if (!mounted || items.isEmpty) {
        return;
      }
      setState(() {
        _communities = items;
        _selectedCommunity = items.first;
        _communityController.text = items.first.name;
      });
    } catch (_) {
      // Allow manual community name/code entry when offline or backend is starting.
    }
  }

  @override
  void dispose() {
    _communityController.dispose();
    _identifierController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 440),
              child: Form(
                key: _formKey,
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    const Icon(Icons.home_work_outlined, size: 64),
                    const SizedBox(height: 16),
                    Text(
                      'Villa Community',
                      textAlign: TextAlign.center,
                      style: Theme.of(context).textTheme.headlineMedium,
                    ),
                    const SizedBox(height: 24),
                    if (_communities.isNotEmpty) ...[
                      DropdownButtonFormField<CommunitySummary>(
                        initialValue: _selectedCommunity,
                        decoration: const InputDecoration(
                          labelText: 'Community',
                          prefixIcon: Icon(Icons.apartment_outlined),
                        ),
                        items: _communities
                            .map(
                              (c) => DropdownMenuItem<CommunitySummary>(
                                value: c,
                                child: Text(
                                  c.city != null && c.city!.isNotEmpty
                                      ? '${c.name} (${c.city})'
                                      : c.name,
                                ),
                              ),
                            )
                            .toList(),
                        onChanged: (selected) {
                          setState(() {
                            _selectedCommunity = selected;
                            if (selected != null) {
                              _communityController.text = selected.name;
                            }
                          });
                        },
                      ),
                    ] else ...[
                      TextFormField(
                        controller: _communityController,
                        decoration: const InputDecoration(
                          labelText: 'Community Name',
                          hintText: 'e.g. Greenwood Villas',
                          prefixIcon: Icon(Icons.apartment_outlined),
                        ),
                        validator: _required,
                      ),
                    ],
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _identifierController,
                      decoration: const InputDecoration(
                        labelText: 'Email or Mobile Number',
                        hintText: 'john@community.com or 9000000004',
                        prefixIcon: Icon(Icons.person_outline),
                      ),
                      keyboardType: TextInputType.emailAddress,
                      validator: _required,
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _passwordController,
                      decoration: const InputDecoration(
                        labelText: 'Password',
                        prefixIcon: Icon(Icons.lock_outline),
                      ),
                      obscureText: true,
                      validator: _required,
                    ),
                    const SizedBox(height: 20),
                    BlocConsumer<AuthBloc, AuthState>(
                      listener: (context, state) {
                        if (state.status == AuthStatus.failure && state.message != null) {
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(content: Text(state.message!)),
                          );
                        }
                      },
                      builder: (context, state) {
                        return FilledButton(
                          onPressed: state.status == AuthStatus.unknown ? null : _submit,
                          child: const Text('Sign in'),
                        );
                      },
                    ),
                    const SizedBox(height: 12),
                    Text(
                      'Accounts are created by your Super Admin or Community Admin.',
                      textAlign: TextAlign.center,
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }

  String? _required(String? value) {
    return value == null || value.trim().isEmpty ? 'Required' : null;
  }

  void _submit() {
    if (!_formKey.currentState!.validate()) {
      return;
    }
    final selected = _selectedCommunity;
    final tenantIdentifier = selected != null ? selected.id : _communityController.text.trim();
    final communityName = selected != null ? selected.name : _communityController.text.trim();

    context.read<AuthBloc>().add(
          AuthLoginRequested(
            identifier: _identifierController.text.trim(),
            password: _passwordController.text,
            tenantId: tenantIdentifier,
            communityName: communityName,
          ),
        );
  }
}
