import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ahim.go_toiversiawal.ReviewModel
import com.ahim.go_toiversiawal.databinding.ItemReviewBinding

class ReviewAdapter(
    private val list: List<ReviewModel>
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemReviewBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.ratingBarItem.rating = item.rating
        holder.binding.tvComment.text = item.comment
    }

    override fun getItemCount(): Int = list.size
}
