package com.example.sonaronoofi

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

abstract class BaseActivity : AppCompatActivity() {

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        setupFooter()
    }

    override fun setContentView(view: View?) {
        super.setContentView(view)
        setupFooter()
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
        super.setContentView(view, params)
        setupFooter()
    }

    private fun setupFooter() {
        val footer = findViewById<View>(R.id.footer) ?: return

        footer.findViewById<ImageButton>(R.id.footer_btn_home)
            ?.setOnClickListener {
                if (this !is ProductListActivity) {
                    val intent = Intent(this, ProductListActivity::class.java)
                        .apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
                    startActivity(intent)
                }
            }

        footer.findViewById<ImageButton>(R.id.footer_btn_search)
            ?.setOnClickListener {
                if (this !is SearchActivity) {
                    val intent = Intent(this, SearchActivity::class.java)
                        .apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
                    startActivity(intent)
                }
            }

        footer.findViewById<ImageButton>(R.id.footer_btn_perfil)
            ?.setOnClickListener {
                if (this !is PerfilActivity) {
                    val intent = Intent(this, PerfilActivity::class.java)
                        .apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
                    startActivity(intent)
                }
            }

        footer.findViewById<ImageButton>(R.id.footer_btn_carrito)
            ?.setOnClickListener {
                val intent = Intent(this, CarritoActivity::class.java)
                    .apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
                startActivity(intent)
            }
    }
}
