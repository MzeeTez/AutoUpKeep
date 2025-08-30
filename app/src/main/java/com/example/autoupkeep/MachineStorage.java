package com.example.autoupkeep;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MachineStorage {
    private final DatabaseReference machinesRef;

    public MachineStorage() {
        machinesRef = FirebaseDatabase.getInstance().getReference("machines");
    }

    public void addMachine(MachineModel machine) {
        machinesRef.child(machine.getId()).setValue(machine);
    }

    public DatabaseReference getMachinesRef() {
        return machinesRef;
    }
}
