import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import com.example.careernest.ui.viewmodels.jobs.JobViewModel

// Note: No owner or defaultArgs are needed in the constructor
class JobViewModelFactory(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    private val applicationRepository: ApplicationRepository,
    private val userRepository: UserRepository
) : AbstractSavedStateViewModelFactory() { // <-- 1. Extend this class

    // 2. Note: SavedStateHandle has been REMOVED from the constructor

    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle // <-- 3. The system PROVIDES the handle here
    ): T {
        if (modelClass.isAssignableFrom(JobViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JobViewModel(
                jobRepository = jobRepository,
                companyRepository = companyRepository,
                applicationRepository = applicationRepository,
                userRepository = userRepository,
                savedStateHandle = handle // <-- 4. Pass the system's handle to the ViewModel
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}