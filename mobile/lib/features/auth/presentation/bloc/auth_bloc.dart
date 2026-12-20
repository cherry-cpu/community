import 'package:equatable/equatable.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import '../../data/auth_repository.dart';

enum AuthStatus { unknown, unauthenticated, authenticated, failure }

class AuthState extends Equatable {
  const AuthState({
    this.status = AuthStatus.unknown,
    this.message,
    this.role,
    this.fullName,
    this.communityName,
  });

  final AuthStatus status;
  final String? message;
  final String? role;
  final String? fullName;
  final String? communityName;

  @override
  List<Object?> get props => [status, message, role, fullName, communityName];
}

abstract class AuthEvent extends Equatable {
  const AuthEvent();

  @override
  List<Object?> get props => [];
}

class AuthStarted extends AuthEvent {
  const AuthStarted();
}

class AuthLoginRequested extends AuthEvent {
  const AuthLoginRequested({
    required this.identifier,
    required this.password,
    required this.tenantId,
    this.communityName,
  });

  final String identifier;
  final String password;
  final String tenantId;
  final String? communityName;

  @override
  List<Object?> get props => [identifier, password, tenantId, communityName];
}

class AuthLogoutRequested extends AuthEvent {
  const AuthLogoutRequested();
}

class AuthBloc extends Bloc<AuthEvent, AuthState> {
  AuthBloc(this._repository) : super(const AuthState()) {
    on<AuthStarted>(_restore);
    on<AuthLoginRequested>(_login);
    on<AuthLogoutRequested>(_logout);
  }

  final AuthRepository _repository;

  Future<List<CommunitySummary>> loadCommunities() => _repository.fetchCommunities();

  Future<void> _restore(AuthStarted event, Emitter<AuthState> emit) async {
    final session = await _repository.restoreSession();
    emit(AuthState(
      status: session == null
          ? AuthStatus.unauthenticated
          : AuthStatus.authenticated,
      role: session?.role,
      fullName: session?.fullName,
      communityName: session?.communityName,
    ));
  }

  Future<void> _login(
    AuthLoginRequested event,
    Emitter<AuthState> emit,
  ) async {
    try {
      final session = await _repository.login(
        identifier: event.identifier,
        password: event.password,
        tenantId: event.tenantId,
        communityName: event.communityName,
      );
      emit(AuthState(
        status: AuthStatus.authenticated,
        role: session.role,
        fullName: session.fullName,
        communityName: session.communityName,
      ));
    } catch (error) {
      emit(AuthState(
        status: AuthStatus.failure,
        message: error.toString(),
      ));
    }
  }

  Future<void> _logout(
    AuthLogoutRequested event,
    Emitter<AuthState> emit,
  ) async {
    await _repository.logout();
    emit(const AuthState(status: AuthStatus.unauthenticated));
  }
}
