package com.ec.fieldops.viewmodel

import androidx.lifecycle.ViewModel
import com.ec.fieldops.repository.FopsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: FopsRepository) : ViewModel() {




}