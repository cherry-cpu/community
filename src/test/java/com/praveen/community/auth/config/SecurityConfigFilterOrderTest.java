package com.praveen.community.auth.config;

import com.praveen.community.auth.controller.AdminUserController;
import com.praveen.community.auth.controller.AuthenticationController;
import com.praveen.community.auth.dto.TokenResponse;
import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.entity.UserRole;
import com.praveen.community.auth.service.AdminUserService;
import com.praveen.community.auth.service.AuthenticationService;
import com.praveen.community.auth.service.JwtService;
import com.praveen.community.bulk.controller.BulkPurchaseController;
import com.praveen.community.bulk.service.BulkPurchaseService;
import com.praveen.community.community.controller.CommunityController;
import com.praveen.community.community.dto.CommunityResponse;
import com.praveen.community.community.entity.Community;
import com.praveen.community.community.repository.CommunityRepository;
import com.praveen.community.community.service.CommunityService;
import com.praveen.community.complaint.controller.ComplaintController;
import com.praveen.community.complaint.service.ComplaintService;
import com.praveen.community.directory.controller.ServiceDirectoryController;
import com.praveen.community.directory.service.ServiceDirectoryService;
import com.praveen.community.marketplace.controller.MarketplaceController;
import com.praveen.community.marketplace.service.MarketplaceService;
import com.praveen.community.poll.controller.PollController;
import com.praveen.community.poll.service.PollService;
import com.praveen.community.reporting.controller.SuperAdminController;
import com.praveen.community.reporting.service.SuperAdminService;
import com.praveen.community.tenant.TenantContextFilter;
import com.praveen.community.visitor.controller.VisitorController;
import com.praveen.community.visitor.service.VisitorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        BulkPurchaseController.class,
        CommunityController.class,
        AuthenticationController.class,
        PollController.class,
        VisitorController.class,
        ComplaintController.class,
        AdminUserController.class,
        SuperAdminController.class,
        MarketplaceController.class,
        ServiceDirectoryController.class
})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class, TenantContextFilter.class})
@TestPropertySource(properties = "security.jwt.secret=test-secret-key-at-least-32-characters-long")
class SecurityConfigFilterOrderTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private BulkPurchaseService bulkPurchaseService;

    @MockBean
    private CommunityService communityService;

    @MockBean
    private CommunityRepository communityRepository;

    @MockBean
    private AuthenticationService authenticationService;

    @MockBean
    private PollService pollService;

    @MockBean
    private VisitorService visitorService;

    @MockBean
    private ComplaintService complaintService;

    @MockBean
    private AdminUserService adminUserService;

    @MockBean
    private SuperAdminService superAdminService;

    @MockBean
    private MarketplaceService marketplaceService;

    @MockBean
    private ServiceDirectoryService serviceDirectoryService;

    private String tokenFor(UUID tenantId, UserRole role) {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setTenantId(tenantId);
        user.setRole(role);
        return jwtService.createAccessToken(user);
    }

    @Test
    void corsPreflightOptions_succeedsWithoutTenantOrAuthHeaders() throws Exception {
        mockMvc.perform(options("/api/bulk-purchases")
                        .header(HttpHeaders.ORIGIN, "http://localhost:52341")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization,X-Tenant-Id"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:52341"));
    }

    @Test
    void authenticatedGet_withMatchingTenantHeader_succeedsWithCorsHeaders() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(bulkPurchaseService.list()).thenReturn(List.of());

        mockMvc.perform(get("/api/bulk-purchases")
                        .header(HttpHeaders.ORIGIN, "http://localhost:52341")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.RESIDENT)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:52341"));
    }

    @Test
    void authenticatedGet_withMismatchedTenantHeader_isForbidden() throws Exception {
        UUID tokenTenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID headerTenantId = UUID.fromString("22222222-2222-2222-2222-222222222222");

        mockMvc.perform(get("/api/bulk-purchases")
                        .header(TenantContextFilter.TENANT_HEADER, headerTenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tokenTenantId, UserRole.RESIDENT)))
                .andExpect(status().isForbidden());
    }

    @Test
    void authenticatedGet_withCommunityNameHeader_succeeds() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Community community = new Community();
        community.setId(tenantId);
        community.setName("Greenwood Villas");
        community.setCode("greenwood");
        community.setActive(true);

        when(communityRepository.findByCodeIgnoreCaseAndActiveTrue("Greenwood Villas"))
                .thenReturn(Optional.empty());
        when(communityRepository.findByNameIgnoreCaseAndActiveTrue("Greenwood Villas"))
                .thenReturn(Optional.of(community));
        when(bulkPurchaseService.list()).thenReturn(List.of());

        mockMvc.perform(get("/api/bulk-purchases")
                        .header(TenantContextFilter.TENANT_HEADER, "Greenwood Villas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.RESIDENT)))
                .andExpect(status().isOk());
    }

    @Test
    void publicGetCommunities_withContextPathAndCorsOrigin_succeedsWithoutAuthOrTenant() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(communityService.listActive()).thenReturn(List.of(
                new CommunityResponse(tenantId, "Greenwood Villas", "greenwood", "Hyderabad", "100 Villa Boulevard", true)
        ));

        mockMvc.perform(get("/concession-service/api/communities")
                        .contextPath("/concession-service")
                        .header(HttpHeaders.ORIGIN, "http://localhost:55757"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:55757"));
    }

    @Test
    void pollsVisitorsParcelsAndComplaints_succeedForResident() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        String token = tokenFor(tenantId, UserRole.RESIDENT);
        when(pollService.list()).thenReturn(List.of());
        when(visitorService.list(any(), anyBoolean(), any())).thenReturn(List.of());
        when(visitorService.listParcels(any(), anyBoolean(), any())).thenReturn(List.of());
        when(complaintService.list(any())).thenReturn(List.of());

        for (String path : List.of("/api/polls", "/api/visitors", "/api/visitors/parcels", "/api/complaints")) {
            mockMvc.perform(get(path)
                            .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void securityRole_canAccessVisitorsParcelsComplaints_andCannotAccessBulkPurchases() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        String token = tokenFor(tenantId, UserRole.SECURITY);
        when(visitorService.list(any(), anyBoolean(), any())).thenReturn(List.of());
        when(visitorService.listParcels(any(), anyBoolean(), any())).thenReturn(List.of());
        when(complaintService.adminList()).thenReturn(List.of());

        mockMvc.perform(get("/api/visitors")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/visitors/parcels")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/complaints")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/bulk-purchases")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerAccount_isRestrictedToSuperAdminOnly() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        String body = "{\"fullName\":\"New User\",\"email\":\"new@community.com\",\"phoneNumber\":\"9876543210\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/register")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/register")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.COMMUNITY_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());

        when(authenticationService.register(any()))
                .thenReturn(new TokenResponse("a", "r", "Bearer", 900, tenantId));

        mockMvc.perform(post("/api/auth/register")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.SUPER_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void superAdminOverview_worksWithoutTenantHeaderForSuperAdmin_andForbidsOthers() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(superAdminService.overview(any())).thenReturn(Map.of("communities", List.of()));

        mockMvc.perform(get("/api/super-admin/overview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.SUPER_ADMIN)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/super-admin/overview")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.COMMUNITY_ADMIN)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminUsers_allowsCommunityAdmin_andForbidsResident() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(adminUserService.listForCurrentTenant()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/users")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.COMMUNITY_ADMIN)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/users")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenFor(tenantId, UserRole.RESIDENT)))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendorRole_accessesVendorAndServiceDetails_andIsForbiddenFromResidentAdminModules() throws Exception {
        UUID tenantId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        String vendorToken = tokenFor(tenantId, UserRole.VENDOR);
        when(marketplaceService.myVendors(any())).thenReturn(List.of());
        when(serviceDirectoryService.myServices(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/marketplace/vendors/mine")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + vendorToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/service-directory/mine")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + vendorToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/bulk-purchases")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + vendorToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/visitors")
                        .header(TenantContextFilter.TENANT_HEADER, tenantId.toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + vendorToken))
                .andExpect(status().isForbidden());
    }
}
