// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import com.example.annapurna.databinding.ActivityAboutBinding;

/**
 * About activity showing app info, developer profile, and family cookbook mission.
 */
public class AboutActivity extends BaseActivity {

    private static final String GITHUB_PROFILE = "https://github.com/ShashankS1011";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityAboutBinding binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnAboutBack.setOnClickListener(v -> finish());
        binding.txtAboutVersion.setText(getString(R.string.version_label, BuildConfig.VERSION_NAME));

        View.OnClickListener openGithub = v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_PROFILE));
                startActivity(intent);
            } catch (Exception ignored) {
            }
        };

        binding.cardDeveloperProfile.setOnClickListener(openGithub);
        binding.txtCreatorCredit.setOnClickListener(openGithub);
    }
}
