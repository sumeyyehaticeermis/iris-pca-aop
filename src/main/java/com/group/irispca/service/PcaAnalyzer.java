package com.group.irispca.service;

import com.group.irispca.model.IrisRecord;
import com.group.irispca.model.PcaResult;
import java.util.List;

/** PCA uygulayan sınıflar için ortak arayüz. */
public interface PcaAnalyzer {
    PcaResult applyPca(List<IrisRecord> records);
}
