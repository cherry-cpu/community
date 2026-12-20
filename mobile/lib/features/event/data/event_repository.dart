import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';
class EventRepository {
 EventRepository({ApiClient? apiClient}):_api=apiClient??ApiClient(); final ApiClient _api;
 Future<void> _restore()async{final p=await SharedPreferences.getInstance();_api.accessToken=p.getString('access_token');_api.tenantId=p.getString('tenant_id');}
 Future<List<dynamic>> list()async{await _restore();return _api.getList('/events');}
 Future<Map<String,dynamic>> attend(String id)async{await _restore();return _api.put('/events/$id/attendance',body:{});}
 Future<Map<String,dynamic>> volunteer(String id)async{await _restore();return _api.put('/events/$id/volunteer',body:{});}
}
