
private void setBusy(boolean busy) {
    session.busy.set(busy);
    updateBusy(busy);
}

private void updateBusy(boolean busy) {
    this.busy = busy;
    cancel.setDisable(!busy || activeTask == null || !cancellable);
    activity.setVisible(busy);
    activity.setManaged(busy);
    operation.setDisable(busy);
    backend.setDisable(busy);
    updateParameterControls();
    open.setDisable(busy);
    clear.setDisable(busy || source == null);
    process.setDisable(busy || source == null);
    save.setDisable(busy || result == null);
}






