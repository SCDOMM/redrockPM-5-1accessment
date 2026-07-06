package com.example.xiwangnotepad.view.fragment

import android.animation.Animator
import android.animation.AnimatorSet
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.xiwangnotepad.R
import com.example.xiwangnotepad.databinding.FragmentHomeBinding
import com.example.xiwangnotepad.repository.data.CardModel
import com.example.xiwangnotepad.utils.acquireAnimator1
import com.example.xiwangnotepad.utils.acquireAnimator2
import com.example.xiwangnotepad.view.ItemTouchHelperCallback
import com.example.xiwangnotepad.view.ItemTouchMoveListener
import com.example.xiwangnotepad.view.activity.HomeDetailActivity
import com.example.xiwangnotepad.view.adapter.HomeAdapter
import com.example.xiwangnotepad.view.adapter.HomeOnClickListener
import com.example.xiwangnotepad.viewmodel.HomeState
import com.example.xiwangnotepad.viewmodel.HomeViewModel

class HomeFragment : Fragment(), ItemTouchMoveListener {
    private var _binding: FragmentHomeBinding? = null
    private val binding: FragmentHomeBinding get() = _binding!!
    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: HomeAdapter

    private var isAnimPlay: Boolean = false
    private val forActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
            viewModel.refreshLiveData()
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        initEvent()
        initRefresh()
        initAnim2()
        return binding.root
    }

    fun initEvent() {
        adapter = HomeAdapter(requireContext())
        adapter.onClickListener = object : HomeOnClickListener {
            override fun onClick(data: CardModel) {
                val intent = Intent(requireContext(), HomeDetailActivity::class.java)
                intent.putExtra("id", data.id)
                forActivityResult.launch(intent)
            }
        }
        binding.homeRvDefault.layoutManager = LinearLayoutManager(requireContext())
        binding.homeRvDefault.adapter = adapter
        val callback = ItemTouchHelperCallback(this)
        val itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(binding.homeRvDefault)

        viewModel.liveData.observe(viewLifecycleOwner) { data ->
            when (data) {
                is HomeState.NormalState -> {
                    data.dataList?.let { adapter.submitArrayList(it) }
                }

                is HomeState.DeleteState -> {
                    adapter.removeItem(data.id)
                }
            }
        }
    }

    fun initRefresh() {
        binding.homeSrlDefault.setOnRefreshListener {
            viewModel.refreshLiveData()
            binding.homeSrlDefault.isRefreshing = false
        }
    }

    fun initAnim1() {
        val animation = AnimationUtils.loadAnimation(context, R.anim.test_anim)
        binding.homeFabTest.setOnClickListener {
            binding.homeFabTest.startAnimation(animation)
        }
    }

    fun initAnim2() {
        val animator1= acquireAnimator1(binding.homeFabTest)
        val animator2=acquireAnimator2(binding.homeFabTest)
        val animSet= AnimatorSet().apply {
            play(animator2).before(animator1)
            duration=1000
        }
        animator2.addListener(object : Animator.AnimatorListener{
            override fun onAnimationCancel(p0: Animator) {
            }
            override fun onAnimationEnd(p0: Animator) {
                binding.homeFabTest.animate().alpha(0.5f).x(50f).y(60f)
            }
            override fun onAnimationRepeat(p0: Animator) {
            }
            override fun onAnimationStart(p0: Animator) {
            }
        })

        binding.homeFabTest.setOnClickListener {
            animSet.start()
        }
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        adapter.moveItem(fromPosition, toPosition)
        return true
    }

    override fun onItemRemove(position: Int): Boolean {
        val id = adapter.foundId(position)
        val dialog = AlertDialog.Builder(context)
        dialog.setTitle("你确定要删除该任务?")
        dialog.setMessage("这会清除您的任务状态!")
        dialog.setCancelable(false)
        dialog.setPositiveButton("确认") { _, _ ->
            adapter.notifyItemChanged(position)
            binding.homeRvDefault.post {
                val viewHolder = binding.homeRvDefault.findViewHolderForAdapterPosition(position)
                if (viewHolder != null) {
                    val animation = AnimationUtils.loadAnimation(context, R.anim.test_anim)
                    viewHolder.itemView.startAnimation(animation)
                    animation.setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationEnd(animation: Animation?) {
                            viewModel.removeItem(id)
                        }

                        override fun onAnimationRepeat(p0: Animation?) {
                        }

                        override fun onAnimationStart(p0: Animation?) {
                        }
                    })
                } else {
                    viewModel.removeItem(id)
                }
            }
        }
        dialog.setNegativeButton("取消") { _, _ ->
            adapter.notifyItemChanged(position)
        }
        dialog.show()
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onItemComplete() {
        val orderList = adapter.getArrayList()
        viewModel.moveItem(orderList)
    }
}