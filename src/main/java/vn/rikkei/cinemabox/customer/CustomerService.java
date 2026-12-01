package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) { this.repository = repository; }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName().trim());
        customer.setEmail(request.email().trim());
        customer.setPhone(request.phone());
        customer.setMemberLevel(request.memberLevel() == null ? "STANDARD" : request.memberLevel());
        return CustomerResponse.from(repository.saveAndFlush(customer));
    }

    public CustomerResponse getById(Long id) {
        return repository.findById(id).map(CustomerResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
    }

    public PageResponse<CustomerResponse> list(int page, int size) {
        Page<CustomerResponse> result = repository.findAll(PageRequest.of(page, size, Sort.by("email").ascending()))
                .map(CustomerResponse::from);
        return PageResponse.from(result);
    }
}
